package com.stalllease.manager.tenant.repository;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TenantProfileRepository extends JpaRepository<TenantProfile, Long> {

    Optional<TenantProfile> findByUser(AppUser user);

    Optional<TenantProfile> findByUserEmailIgnoreCase(String email);

    @Query("""
            select profile
            from TenantProfile profile
            join fetch profile.user user
            where (:status is null or profile.verificationStatus = :status)
              and (
                :search is null
                or lower(profile.displayName) like lower(concat('%', :search, '%'))
                or lower(user.email) like lower(concat('%', :search, '%'))
                or lower(coalesce(profile.businessName, '')) like lower(concat('%', :search, '%'))
                or lower(coalesce(profile.phone, '')) like lower(concat('%', :search, '%'))
              )
            order by profile.updatedAt desc
            """)
    List<TenantProfile> findAdminProfiles(
            @Param("status") TenantVerificationStatus status,
            @Param("search") String search
    );
}
