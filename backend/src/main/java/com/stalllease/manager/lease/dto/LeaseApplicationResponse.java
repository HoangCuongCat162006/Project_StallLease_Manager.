package com.stalllease.manager.lease.dto;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.payment.entity.PaymentMethod;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.tenant.entity.TenantProfile;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeaseApplicationResponse(
        Long id,
        Long tenantProfileId,
        String tenantDisplayName,
        String tenantEmail,
        Long stallId,
        String stallCode,
        String stallName,
        String areaName,
        String stallType,
        BigDecimal monthlyPrice,
        BigDecimal depositAmount,
        LocalDate startDate,
        LocalDate endDate,
        String businessLine,
        String note,
        LeaseApplicationStatus status,
        String reviewNote,
        String reviewedByName,
        LocalDateTime reviewedAt,
        Long depositPaymentId,
        PaymentStatus depositPaymentStatus,
        LocalDateTime depositDueAt,
        LocalDateTime depositPaidAt,
        PaymentMethod depositPaymentMethod,
        String depositTransactionCode,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static LeaseApplicationResponse from(LeaseApplication application) {
        return from(application, null);
    }

    public static LeaseApplicationResponse from(LeaseApplication application, PaymentTransaction depositPayment) {
        TenantProfile profile = application.getTenantProfile();
        Stall stall = application.getStall();
        AppUser reviewer = application.getReviewedBy();
        return new LeaseApplicationResponse(
                application.getId(),
                profile.getId(),
                profile.getDisplayName(),
                profile.getUser().getEmail(),
                stall.getId(),
                stall.getCode(),
                stall.getName(),
                stall.getArea().getName(),
                stall.getType().name(),
                stall.getMonthlyPrice(),
                stall.getDepositAmount(),
                application.getStartDate(),
                application.getEndDate(),
                application.getBusinessLine(),
                application.getNote(),
                application.getStatus(),
                application.getReviewNote(),
                reviewer == null ? null : reviewer.getFullName(),
                application.getReviewedAt(),
                depositPayment == null ? null : depositPayment.getId(),
                depositPayment == null ? null : depositPayment.getStatus(),
                depositPayment == null ? null : depositPayment.getDueAt(),
                depositPayment == null ? null : depositPayment.getPaidAt(),
                depositPayment == null ? null : depositPayment.getPaymentMethod(),
                depositPayment == null ? null : depositPayment.getTransactionCode(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }
}
