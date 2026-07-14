package com.stalllease.manager.tenant.dto;

import com.stalllease.manager.tenant.entity.TenantType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TenantProfileUpdateRequest(
        @NotNull(message = "Loại khách thuê không được để trống")
        TenantType tenantType,

        @NotBlank(message = "Tên hiển thị không được để trống")
        @Size(max = 160, message = "Tên hiển thị tối đa 160 ký tự")
        String displayName,

        @Size(max = 30, message = "Số điện thoại tối đa 30 ký tự")
        String phone,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String address,

        @Size(max = 120, message = "Tên doanh nghiệp tối đa 120 ký tự")
        String businessName,

        @Size(max = 80, message = "Mã số thuế tối đa 80 ký tự")
        String taxCode,

        @Size(max = 120, message = "Ngành hàng tối đa 120 ký tự")
        String businessLine,

        @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
        String notes
) {
}
