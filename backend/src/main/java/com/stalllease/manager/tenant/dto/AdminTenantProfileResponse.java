package com.stalllease.manager.tenant.dto;

import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.entity.TenantType;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import java.time.LocalDateTime;

public record AdminTenantProfileResponse(
        Long id,
        Long userId,
        String fullName,
        String email,
        String accountPhone,
        TenantType tenantType,
        String displayName,
        String phone,
        String address,
        String businessName,
        String taxCode,
        String businessLine,
        String notes,
        TenantVerificationStatus verificationStatus,
        long documentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AdminTenantProfileResponse from(TenantProfile profile, long documentCount) {
        return new AdminTenantProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getFullName(),
                profile.getUser().getEmail(),
                profile.getUser().getPhone(),
                profile.getTenantType(),
                profile.getDisplayName(),
                profile.getPhone(),
                profile.getAddress(),
                profile.getBusinessName(),
                profile.getTaxCode(),
                profile.getBusinessLine(),
                profile.getNotes(),
                profile.getVerificationStatus(),
                documentCount,
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
