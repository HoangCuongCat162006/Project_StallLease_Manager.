package com.stalllease.manager.lease.repository;

import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.tenant.entity.TenantProfile;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaseApplicationRepository extends JpaRepository<LeaseApplication, Long> {

    List<LeaseApplication> findByTenantProfileOrderByCreatedAtDesc(TenantProfile tenantProfile);

    Optional<LeaseApplication> findByIdAndTenantProfile(Long id, TenantProfile tenantProfile);

    List<LeaseApplication> findByStatusOrderByCreatedAtDesc(LeaseApplicationStatus status);

    List<LeaseApplication> findAllByOrderByCreatedAtDesc();

    long countByStatus(LeaseApplicationStatus status);

    boolean existsByStall(Stall stall);

    boolean existsByTenantProfileAndStallAndStatusIn(
            TenantProfile tenantProfile,
            Stall stall,
            Collection<LeaseApplicationStatus> statuses
    );

    boolean existsByStallAndStatusAndIdNot(Stall stall, LeaseApplicationStatus status, Long id);

    boolean existsByStallAndStatusInAndIdNot(
            Stall stall,
            Collection<LeaseApplicationStatus> statuses,
            Long id
    );
}
