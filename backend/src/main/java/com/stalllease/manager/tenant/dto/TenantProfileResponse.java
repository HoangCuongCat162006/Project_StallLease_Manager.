package com.stalllease.manager.tenant.dto;

import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.entity.TenantType;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;

public record TenantProfileResponse(
        Long id,
        Long userId,
        String email,
        TenantType tenantType,
        String displayName,
        String phone,
        String address,
        String businessName,
        String taxCode,
        String businessLine,
        String notes,
        TenantVerificationStatus verificationStatus
) {
    public static TenantProfileResponse from(TenantProfile profile) {
        return new TenantProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getEmail(),
                profile.getTenantType(),
                profile.getDisplayName(),
                profile.getPhone(),
                profile.getAddress(),
                profile.getBusinessName(),
                profile.getTaxCode(),
                profile.getBusinessLine(),
                profile.getNotes(),
                profile.getVerificationStatus()
        );
    }
}
