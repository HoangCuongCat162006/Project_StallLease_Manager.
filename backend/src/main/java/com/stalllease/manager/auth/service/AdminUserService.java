package com.stalllease.manager.auth.service;

import com.stalllease.manager.auth.dto.AdminUserCreateRequest;
import com.stalllease.manager.auth.dto.AdminUserResponse;
import com.stalllease.manager.auth.dto.AdminUserUpdateRequest;
import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.entity.UserRole;
import com.stalllease.manager.auth.repository.UserRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> findAll(UserRole role, Boolean enabled, String search) {
        String keyword = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return userRepository.findAll().stream()
                .filter(user -> role == null || user.getRole() == role)
                .filter(user -> enabled == null || user.isEnabled() == enabled)
                .filter(user -> keyword.isBlank()
                        || user.getFullName().toLowerCase(Locale.ROOT).contains(keyword)
                        || user.getEmail().toLowerCase(Locale.ROOT).contains(keyword))
                .sorted(Comparator.comparing(AppUser::getCreatedAt).reversed())
                .map(AdminUserResponse::from)
                .toList();
    }

    @Transactional
    public AdminUserResponse create(AdminUserCreateRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email đã được sử dụng");
        }
        AppUser user = new AppUser(
                request.fullName().trim(),
                email,
                blankToNull(request.phone()),
                passwordEncoder.encode(request.password()),
                request.role()
        );
        user.setEnabled(request.enabled());
        user.setEmailVerified(request.emailVerified());
        return AdminUserResponse.from(userRepository.save(user));
    }

    @Transactional
    public AdminUserResponse update(Long id, String currentAdminEmail, AdminUserUpdateRequest request) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
        boolean editingSelf = user.getEmail().equalsIgnoreCase(currentAdminEmail);
        if (editingSelf && (!request.enabled() || request.role() != UserRole.ADMIN)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Admin không thể tự khóa tài khoản hoặc tự hạ quyền của chính mình"
            );
        }
        user.setFullName(request.fullName().trim());
        user.setPhone(blankToNull(request.phone()));
        user.setRole(request.role());
        user.setEnabled(request.enabled());
        user.setEmailVerified(request.emailVerified());
        return AdminUserResponse.from(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
