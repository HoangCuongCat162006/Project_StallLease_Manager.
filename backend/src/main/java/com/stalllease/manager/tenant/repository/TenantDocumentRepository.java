package com.stalllease.manager.tenant.repository;

import com.stalllease.manager.tenant.entity.TenantDocument;
import com.stalllease.manager.tenant.entity.TenantProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantDocumentRepository extends JpaRepository<TenantDocument, Long> {

    List<TenantDocument> findByTenantProfileOrderByIdDesc(TenantProfile tenantProfile);

    Optional<TenantDocument> findByIdAndTenantProfile(Long id, TenantProfile tenantProfile);

    long countByTenantProfile(TenantProfile tenantProfile);
}
