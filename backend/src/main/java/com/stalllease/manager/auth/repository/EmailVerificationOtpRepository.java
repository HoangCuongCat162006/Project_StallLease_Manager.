package com.stalllease.manager.auth.repository;

import com.stalllease.manager.auth.entity.EmailVerificationOtp;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailVerificationOtpRepository extends JpaRepository<EmailVerificationOtp, Long> {

    Optional<EmailVerificationOtp> findTopByEmailIgnoreCaseAndConsumedAtIsNullOrderByIdDesc(String email);

    void deleteByEmailIgnoreCase(String email);
}
