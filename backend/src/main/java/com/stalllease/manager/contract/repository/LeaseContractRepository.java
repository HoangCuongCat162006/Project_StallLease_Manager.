package com.stalllease.manager.contract.repository;

import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.stall.entity.Stall;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaseContractRepository extends JpaRepository<LeaseContract, Long> {

    List<LeaseContract> findAllByOrderByCreatedAtDesc();

    List<LeaseContract> findByStatusOrderByCreatedAtDesc(ContractStatus status);

    List<LeaseContract> findByStatusAndEndDateBetweenOrderByEndDateAsc(
            ContractStatus status,
            LocalDate startDate,
            LocalDate endDate
    );

    List<LeaseContract> findByStatusAndEndDateBeforeOrderByEndDateAsc(ContractStatus status, LocalDate date);

    List<LeaseContract> findByTenantProfileOrderByCreatedAtDesc(TenantProfile tenantProfile);

    Optional<LeaseContract> findByIdAndTenantProfile(Long id, TenantProfile tenantProfile);

    Optional<LeaseContract> findByLeaseApplication(LeaseApplication leaseApplication);

    boolean existsByLeaseApplication(LeaseApplication leaseApplication);

    boolean existsByStall(Stall stall);

    boolean existsByContractNumber(String contractNumber);

    long countByStatus(ContractStatus status);

    long countByStatusAndEndDateBetween(ContractStatus status, LocalDate startDate, LocalDate endDate);

    long countByStatusAndEndDateBefore(ContractStatus status, LocalDate date);
}
