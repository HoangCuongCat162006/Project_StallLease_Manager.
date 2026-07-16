package com.stalllease.manager.payment.entity;

import com.stalllease.manager.common.model.AuditableEntity;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.lease.entity.LeaseApplication;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lease_application_id", nullable = false)
    private LeaseApplication leaseApplication;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lease_contract_id")
    private LeaseContract leaseContract;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private PaymentType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private PaymentStatus status = PaymentStatus.UNPAID;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(length = 7)
    private String billingPeriod;

    private LocalDateTime dueAt;

    private LocalDateTime paidAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private PaymentMethod paymentMethod;

    @Column(length = 80)
    private String transactionCode;

    @Column(length = 80)
    private String providerTransactionCode;

    @Column(length = 20)
    private String providerResponseCode;

    private LocalDateTime paymentInitiatedAt;

    private LocalDateTime cancelledAt;

    @Column(columnDefinition = "TEXT")
    private String cancellationReason;

    @Column(columnDefinition = "TEXT")
    private String note;

    protected PaymentTransaction() {
    }

    public PaymentTransaction(
            LeaseApplication leaseApplication,
            PaymentType type,
            BigDecimal amount,
            LocalDateTime dueAt,
            String note
    ) {
        this.leaseApplication = leaseApplication;
        this.type = type;
        this.amount = amount;
        this.dueAt = dueAt;
        this.note = note;
    }

    public PaymentTransaction(
            LeaseApplication leaseApplication,
            LeaseContract leaseContract,
            PaymentType type,
            BigDecimal amount,
            String billingPeriod,
            LocalDateTime dueAt,
            String note
    ) {
        this.leaseApplication = leaseApplication;
        this.leaseContract = leaseContract;
        this.type = type;
        this.amount = amount;
        this.billingPeriod = billingPeriod;
        this.dueAt = dueAt;
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public LeaseApplication getLeaseApplication() {
        return leaseApplication;
    }

    public LeaseContract getLeaseContract() {
        return leaseContract;
    }

    public void setLeaseContract(LeaseContract leaseContract) {
        this.leaseContract = leaseContract;
    }

    public PaymentType getType() {
        return type;
    }

    public void setType(PaymentType type) {
        this.type = type;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getBillingPeriod() {
        return billingPeriod;
    }

    public void setBillingPeriod(String billingPeriod) {
        this.billingPeriod = billingPeriod;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionCode() {
        return transactionCode;
    }

    public void setTransactionCode(String transactionCode) {
        this.transactionCode = transactionCode;
    }

    public String getProviderTransactionCode() {
        return providerTransactionCode;
    }

    public void setProviderTransactionCode(String providerTransactionCode) {
        this.providerTransactionCode = providerTransactionCode;
    }

    public String getProviderResponseCode() {
        return providerResponseCode;
    }

    public void setProviderResponseCode(String providerResponseCode) {
        this.providerResponseCode = providerResponseCode;
    }

    public LocalDateTime getPaymentInitiatedAt() {
        return paymentInitiatedAt;
    }

    public void setPaymentInitiatedAt(LocalDateTime paymentInitiatedAt) {
        this.paymentInitiatedAt = paymentInitiatedAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
