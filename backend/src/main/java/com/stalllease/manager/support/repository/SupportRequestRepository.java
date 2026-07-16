package com.stalllease.manager.support.repository;

import com.stalllease.manager.support.entity.SupportRequest;
import com.stalllease.manager.tenant.entity.TenantProfile;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportRequestRepository extends JpaRepository<SupportRequest, Long> {

    List<SupportRequest> findByTenantProfileOrderByCreatedAtDesc(TenantProfile tenantProfile);

    List<SupportRequest> findAllByOrderByCreatedAtDesc();
}
