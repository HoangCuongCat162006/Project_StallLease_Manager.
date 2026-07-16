package com.stalllease.manager.auth.entity;

import com.stalllease.manager.common.model.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_verification_otps")
public class EmailVerificationOtp extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String email;

    @Column(nullable = false, length = 100)
    private String otpHash;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private int attempts;

    @Column(nullable = false)
    private int resendCount;

    @Column(nullable = false)
    private LocalDateTime lastSentAt;

    private LocalDateTime consumedAt;

    protected EmailVerificationOtp() {
    }

    public EmailVerificationOtp(String email, String otpHash, LocalDateTime expiresAt, LocalDateTime sentAt) {
        this.email = email;
        this.otpHash = otpHash;
        this.expiresAt = expiresAt;
        this.lastSentAt = sentAt;
    }

    public String getEmail() {
        return email;
    }

    public String getOtpHash() {
        return otpHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public int getResendCount() {
        return resendCount;
    }

    public LocalDateTime getLastSentAt() {
        return lastSentAt;
    }

    public LocalDateTime getConsumedAt() {
        return consumedAt;
    }

    public boolean isExpired(LocalDateTime now) {
        return expiresAt.isBefore(now);
    }

    public boolean isConsumed() {
        return consumedAt != null;
    }

    public void recordFailedAttempt() {
        attempts++;
    }

    public void renew(String nextOtpHash, LocalDateTime nextExpiresAt, LocalDateTime sentAt) {
        otpHash = nextOtpHash;
        expiresAt = nextExpiresAt;
        lastSentAt = sentAt;
        attempts = 0;
        resendCount++;
        consumedAt = null;
    }

    public void consume(LocalDateTime now) {
        consumedAt = now;
    }
}
