package com.stalllease.manager.payment.dto;

import com.stalllease.manager.payment.entity.PaymentMethod;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long leaseApplicationId,
        Long leaseContractId,
        PaymentType type,
        PaymentStatus status,
        BigDecimal amount,
        String billingPeriod,
        LocalDateTime dueAt,
        LocalDateTime paidAt,
        PaymentMethod paymentMethod,
        String transactionCode,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static PaymentResponse from(PaymentTransaction payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getLeaseApplication().getId(),
                payment.getLeaseContract() == null ? null : payment.getLeaseContract().getId(),
                payment.getType(),
                payment.getStatus(),
                payment.getAmount(),
                payment.getBillingPeriod(),
                payment.getDueAt(),
                payment.getPaidAt(),
                payment.getPaymentMethod(),
                payment.getTransactionCode(),
                payment.getNote(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
