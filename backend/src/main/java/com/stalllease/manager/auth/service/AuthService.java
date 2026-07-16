package com.stalllease.manager.auth.service;

import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.EmailVerificationChallengeResponse;
import com.stalllease.manager.auth.dto.EmailVerificationRequest;
import com.stalllease.manager.auth.dto.ForgotPasswordRequest;
import com.stalllease.manager.auth.dto.ForgotPasswordResponse;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.auth.dto.RegisterRequest;
import com.stalllease.manager.auth.dto.ResendEmailVerificationRequest;
import com.stalllease.manager.auth.dto.ResetPasswordRequest;
import com.stalllease.manager.auth.dto.UserProfileResponse;
import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.entity.EmailVerificationOtp;
import com.stalllease.manager.auth.entity.PasswordResetOtp;
import com.stalllease.manager.auth.entity.UserRole;
import com.stalllease.manager.auth.repository.EmailVerificationOtpRepository;
import com.stalllease.manager.auth.repository.PasswordResetOtpRepository;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.auth.security.JwtService;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final EmailVerificationOtpRepository emailVerificationOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthMailService authMailService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long otpExpirationMinutes;
    private final int maxOtpAttempts;
    private final long verificationOtpExpirationMinutes;
    private final int maxVerificationOtpAttempts;
    private final long verificationResendCooldownSeconds;
    private final int maxVerificationResends;

    public AuthService(
            UserRepository userRepository,
            PasswordResetOtpRepository otpRepository,
            EmailVerificationOtpRepository emailVerificationOtpRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AuthMailService authMailService,
            @Value("${app.auth.reset-otp.expiration-minutes:10}") long otpExpirationMinutes,
            @Value("${app.auth.reset-otp.max-attempts:5}") int maxOtpAttempts,
            @Value("${app.auth.verification-otp.expiration-minutes:10}") long verificationOtpExpirationMinutes,
            @Value("${app.auth.verification-otp.max-attempts:5}") int maxVerificationOtpAttempts,
            @Value("${app.auth.verification-otp.resend-cooldown-seconds:60}") long verificationResendCooldownSeconds,
            @Value("${app.auth.verification-otp.max-resends:3}") int maxVerificationResends
    ) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.emailVerificationOtpRepository = emailVerificationOtpRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.authMailService = authMailService;
        this.otpExpirationMinutes = otpExpirationMinutes;
        this.maxOtpAttempts = maxOtpAttempts;
        this.verificationOtpExpirationMinutes = verificationOtpExpirationMinutes;
        this.maxVerificationOtpAttempts = maxVerificationOtpAttempts;
        this.verificationResendCooldownSeconds = verificationResendCooldownSeconds;
        this.maxVerificationResends = maxVerificationResends;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Email hoặc mật khẩu không đúng"
                ));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng");
        }
        if (!user.isEmailVerified()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Email chưa được xác minh. Vui lòng nhập OTP hoặc yêu cầu gửi lại mã."
            );
        }
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password())
            );
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng");
        }

        user.setLastLoginAt(LocalDateTime.now());
        return tokenResponse(user);
    }

    @Transactional
    public EmailVerificationChallengeResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email đã được sử dụng");
        }

        AppUser user = new AppUser(
                request.fullName().trim(),
                email,
                blankToNull(request.phone()),
                passwordEncoder.encode(request.password()),
                UserRole.USER
        );
        user.setEmailVerified(false);
        userRepository.save(user);
        return issueEmailVerificationOtp(user, false);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthResponse verifyEmail(EmailVerificationRequest request) {
        String email = normalizeEmail(request.email());
        AppUser user = findUserByEmail(email);
        if (user.isEmailVerified()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email đã được xác minh. Vui lòng đăng nhập.");
        }

        EmailVerificationOtp verificationOtp = emailVerificationOtpRepository
                .findTopByEmailIgnoreCaseAndConsumedAtIsNullOrderByIdDesc(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP không hợp lệ"));
        LocalDateTime now = LocalDateTime.now();
        if (verificationOtp.isConsumed() || verificationOtp.isExpired(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP đã hết hạn");
        }
        if (verificationOtp.getAttempts() >= maxVerificationOtpAttempts) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP đã bị khóa do nhập sai quá nhiều lần");
        }
        if (!passwordEncoder.matches(request.otp(), verificationOtp.getOtpHash())) {
            verificationOtp.recordFailedAttempt();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP không đúng");
        }

        verificationOtp.consume(now);
        user.setEmailVerified(true);
        return tokenResponse(user);
    }

    @Transactional
    public EmailVerificationChallengeResponse resendEmailVerification(ResendEmailVerificationRequest request) {
        String email = normalizeEmail(request.email());
        AppUser user = findUserByEmail(email);
        if (user.isEmailVerified()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email đã được xác minh. Vui lòng đăng nhập.");
        }
        return issueEmailVerificationOtp(user, true);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse me(String email) {
        return UserProfileResponse.from(findUserByEmail(email));
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        String email = normalizeEmail(request.email());
        return userRepository.findByEmailIgnoreCase(email)
                .map(user -> issueResetOtp(email))
                .orElseGet(() -> new ForgotPasswordResponse(
                        "Nếu email tồn tại trong hệ thống, mã OTP sẽ được gửi trong ít phút.",
                        null,
                        null
                ));
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void resetPassword(ResetPasswordRequest request) {
        String email = normalizeEmail(request.email());
        AppUser user = findUserByEmail(email);
        PasswordResetOtp resetOtp = otpRepository
                .findTopByEmailIgnoreCaseAndConsumedAtIsNullOrderByIdDesc(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP không hợp lệ"));

        LocalDateTime now = LocalDateTime.now();
        if (resetOtp.isConsumed() || resetOtp.isExpired(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP đã hết hạn");
        }
        if (resetOtp.getAttempts() >= maxOtpAttempts) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP đã bị khóa do nhập sai quá nhiều lần");
        }
        if (!passwordEncoder.matches(request.otp(), resetOtp.getOtpHash())) {
            resetOtp.recordFailedAttempt();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP không đúng");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        resetOtp.consume(now);
    }

    private ForgotPasswordResponse issueResetOtp(String email) {
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(otpExpirationMinutes);

        otpRepository.deleteByEmailIgnoreCase(email);
        otpRepository.save(new PasswordResetOtp(email, passwordEncoder.encode(otp), expiresAt));

        boolean sent = authMailService.sendPasswordResetOtp(email, otp);
        String message = sent
                ? "Mã OTP đã được gửi đến email của bạn."
                : "Chưa cấu hình email SMTP, hệ thống trả mã OTP demo để test local.";
        return new ForgotPasswordResponse(message, sent ? null : otp, expiresAt);
    }

    private EmailVerificationChallengeResponse issueEmailVerificationOtp(AppUser user, boolean resend) {
        LocalDateTime now = LocalDateTime.now();
        String email = user.getEmail();
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        LocalDateTime expiresAt = now.plusMinutes(verificationOtpExpirationMinutes);
        EmailVerificationOtp verificationOtp;

        if (resend) {
            verificationOtp = emailVerificationOtpRepository
                    .findTopByEmailIgnoreCaseAndConsumedAtIsNullOrderByIdDesc(email)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Không tìm thấy yêu cầu xác minh email"
                    ));
            LocalDateTime resendAvailableAt = verificationOtp.getLastSentAt()
                    .plusSeconds(verificationResendCooldownSeconds);
            if (resendAvailableAt.isAfter(now)) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Vui lòng chờ trước khi yêu cầu gửi lại OTP"
                );
            }
            if (verificationOtp.getResendCount() >= maxVerificationResends) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Đã vượt quá số lần gửi lại OTP cho phép"
                );
            }
            verificationOtp.renew(passwordEncoder.encode(otp), expiresAt, now);
        } else {
            emailVerificationOtpRepository.deleteByEmailIgnoreCase(email);
            verificationOtp = emailVerificationOtpRepository.save(new EmailVerificationOtp(
                    email,
                    passwordEncoder.encode(otp),
                    expiresAt,
                    now
            ));
        }

        boolean sent = authMailService.sendEmailVerificationOtp(email, otp);
        String message = sent
                ? "Mã OTP xác minh đã được gửi đến email của bạn."
                : "Chưa cấu hình SMTP, hệ thống trả mã OTP demo để test local.";
        LocalDateTime resendAvailableAt = now.plusSeconds(verificationResendCooldownSeconds);
        int resendsRemaining = Math.max(0, maxVerificationResends - verificationOtp.getResendCount());
        return new EmailVerificationChallengeResponse(
                message,
                email,
                sent ? null : otp,
                expiresAt,
                resendAvailableAt,
                resendsRemaining
        );
    }

    private AuthResponse tokenResponse(AppUser user) {
        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.expiresAt(),
                UserProfileResponse.from(user)
        );
    }

    private AppUser findUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
