package com.stalllease.manager.auth.repository;

import com.stalllease.manager.auth.entity.PasswordResetOtp;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp> findTopByEmailIgnoreCaseAndConsumedAtIsNullOrderByIdDesc(String email);

    void deleteByEmailIgnoreCase(String email);
}
