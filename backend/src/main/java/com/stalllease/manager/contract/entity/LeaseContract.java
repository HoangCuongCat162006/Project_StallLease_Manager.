package com.stalllease.manager.contract.entity;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.common.model.AuditableEntity;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.tenant.entity.TenantProfile;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "lease_contracts")
public class LeaseContract extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lease_application_id", nullable = false, unique = true)
    private LeaseApplication leaseApplication;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_profile_id", nullable = false)
    private TenantProfile tenantProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stall_id", nullable = false)
    private Stall stall;

    @Column(nullable = false, unique = true, length = 60)
    private String contractNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ContractStatus status = ContractStatus.DRAFT;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal depositAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyRent;

    @Column(columnDefinition = "TEXT")
    private String terms;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private AppUser createdBy;

    private LocalDateTime activatedAt;

    private LocalDateTime terminatedAt;

    @Column(columnDefinition = "TEXT")
    private String terminationReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminated_by_id")
    private AppUser terminatedBy;

    protected LeaseContract() {
    }

    public LeaseContract(
            LeaseApplication leaseApplication,
            TenantProfile tenantProfile,
            Stall stall,
            String contractNumber,
            ContractStatus status,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal depositAmount,
            BigDecimal monthlyRent,
            String terms,
            AppUser createdBy,
            LocalDateTime activatedAt
    ) {
        this.leaseApplication = leaseApplication;
        this.tenantProfile = tenantProfile;
        this.stall = stall;
        this.contractNumber = contractNumber;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.depositAmount = depositAmount;
        this.monthlyRent = monthlyRent;
        this.terms = terms;
        this.createdBy = createdBy;
        this.activatedAt = activatedAt;
    }

    public Long getId() {
        return id;
    }

    public LeaseApplication getLeaseApplication() {
        return leaseApplication;
    }

    public TenantProfile getTenantProfile() {
        return tenantProfile;
    }

    public Stall getStall() {
        return stall;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public ContractStatus getStatus() {
        return status;
    }

    public void setStatus(ContractStatus status) {
        this.status = status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(BigDecimal monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public String getTerms() {
        return terms;
    }

    public void setTerms(String terms) {
        this.terms = terms;
    }

    public AppUser getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getActivatedAt() {
        return activatedAt;
    }

    public void setActivatedAt(LocalDateTime activatedAt) {
        this.activatedAt = activatedAt;
    }

    public LocalDateTime getTerminatedAt() {
        return terminatedAt;
    }

    public void setTerminatedAt(LocalDateTime terminatedAt) {
        this.terminatedAt = terminatedAt;
    }

    public String getTerminationReason() {
        return terminationReason;
    }

    public void setTerminationReason(String terminationReason) {
        this.terminationReason = terminationReason;
    }

    public AppUser getTerminatedBy() {
        return terminatedBy;
    }

    public void setTerminatedBy(AppUser terminatedBy) {
        this.terminatedBy = terminatedBy;
    }
}
