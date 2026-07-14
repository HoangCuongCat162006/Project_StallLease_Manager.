package com.stalllease.manager.tenant.dto;

import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TenantVerificationUpdateRequest(
        @NotNull(message = "Trạng thái xác minh không được để trống")
        TenantVerificationStatus verificationStatus,

        @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
        String notes
) {
}
