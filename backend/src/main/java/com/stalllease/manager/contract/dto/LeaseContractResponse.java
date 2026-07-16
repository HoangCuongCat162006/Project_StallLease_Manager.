package com.stalllease.manager.contract.dto;

import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record LeaseContractResponse(
        Long id,
        Long leaseApplicationId,
        Long tenantProfileId,
        String tenantDisplayName,
        String tenantEmail,
        Long stallId,
        String stallCode,
        String stallName,
        String areaName,
        String contractNumber,
        ContractStatus status,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal depositAmount,
        BigDecimal monthlyRent,
        String terms,
        String createdByName,
        LocalDateTime activatedAt,
        LocalDateTime terminatedAt,
        String terminationReason,
        String terminatedByName,
        long daysUntilEnd,
        boolean expiringSoon,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static LeaseContractResponse from(LeaseContract contract) {
        long daysUntilEnd = ChronoUnit.DAYS.between(LocalDate.now(), contract.getEndDate());
        return new LeaseContractResponse(
                contract.getId(),
                contract.getLeaseApplication().getId(),
                contract.getTenantProfile().getId(),
                contract.getTenantProfile().getDisplayName(),
                contract.getTenantProfile().getUser().getEmail(),
                contract.getStall().getId(),
                contract.getStall().getCode(),
                contract.getStall().getName(),
                contract.getStall().getArea().getName(),
                contract.getContractNumber(),
                contract.getStatus(),
                contract.getStartDate(),
                contract.getEndDate(),
                contract.getDepositAmount(),
                contract.getMonthlyRent(),
                contract.getTerms(),
                contract.getCreatedBy().getFullName(),
                contract.getActivatedAt(),
                contract.getTerminatedAt(),
                contract.getTerminationReason(),
                contract.getTerminatedBy() == null ? null : contract.getTerminatedBy().getFullName(),
                daysUntilEnd,
                contract.getStatus() == ContractStatus.ACTIVE && daysUntilEnd >= 0 && daysUntilEnd <= 30,
                contract.getCreatedAt(),
                contract.getUpdatedAt()
        );
    }
}
