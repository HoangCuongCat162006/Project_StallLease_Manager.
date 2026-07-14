package com.stalllease.manager.auth.service;

import com.stalllease.manager.auth.dto.AuthResponse;
import com.stalllease.manager.auth.dto.ForgotPasswordRequest;
import com.stalllease.manager.auth.dto.ForgotPasswordResponse;
import com.stalllease.manager.auth.dto.LoginRequest;
import com.stalllease.manager.auth.dto.RegisterRequest;
import com.stalllease.manager.auth.dto.ResetPasswordRequest;
import com.stalllease.manager.auth.dto.UserProfileResponse;
import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.entity.PasswordResetOtp;
import com.stalllease.manager.auth.entity.UserRole;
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
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthMailService authMailService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long otpExpirationMinutes;
    private final int maxOtpAttempts;

    public AuthService(
            UserRepository userRepository,
            PasswordResetOtpRepository otpRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AuthMailService authMailService,
            @Value("${app.auth.reset-otp.expiration-minutes:10}") long otpExpirationMinutes,
            @Value("${app.auth.reset-otp.max-attempts:5}") int maxOtpAttempts
    ) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.authMailService = authMailService;
        this.otpExpirationMinutes = otpExpirationMinutes;
        this.maxOtpAttempts = maxOtpAttempts;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password())
            );
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng");
        }

        AppUser user = findUserByEmail(email);
        user.setLastLoginAt(LocalDateTime.now());
        return tokenResponse(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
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
        user.setEmailVerified(true);
        userRepository.save(user);
        return tokenResponse(user);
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

    @Transactional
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
