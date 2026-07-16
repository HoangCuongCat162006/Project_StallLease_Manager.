package com.stalllease.manager.billing.dto;

import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.payment.entity.PaymentMethod;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RentInvoiceResponse(
        Long id,
        Long leaseApplicationId,
        Long leaseContractId,
        String contractNumber,
        Long tenantProfileId,
        String tenantDisplayName,
        String tenantEmail,
        Long stallId,
        String stallCode,
        String stallName,
        String areaName,
        PaymentType type,
        PaymentStatus status,
        BigDecimal amount,
        String billingPeriod,
        LocalDateTime dueAt,
        LocalDateTime paidAt,
        PaymentMethod paymentMethod,
        String transactionCode,
        LocalDateTime cancelledAt,
        String cancellationReason,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static RentInvoiceResponse from(PaymentTransaction invoice) {
        LeaseContract contract = invoice.getLeaseContract();
        return new RentInvoiceResponse(
                invoice.getId(),
                invoice.getLeaseApplication().getId(),
                contract == null ? null : contract.getId(),
                contract == null ? null : contract.getContractNumber(),
                invoice.getLeaseApplication().getTenantProfile().getId(),
                invoice.getLeaseApplication().getTenantProfile().getDisplayName(),
                invoice.getLeaseApplication().getTenantProfile().getUser().getEmail(),
                invoice.getLeaseApplication().getStall().getId(),
                invoice.getLeaseApplication().getStall().getCode(),
                invoice.getLeaseApplication().getStall().getName(),
                invoice.getLeaseApplication().getStall().getArea().getName(),
                invoice.getType(),
                invoice.getStatus(),
                invoice.getAmount(),
                invoice.getBillingPeriod(),
                invoice.getDueAt(),
                invoice.getPaidAt(),
                invoice.getPaymentMethod(),
                invoice.getTransactionCode(),
                invoice.getCancelledAt(),
                invoice.getCancellationReason(),
                invoice.getNote(),
                invoice.getCreatedAt(),
                invoice.getUpdatedAt()
        );
    }
}
