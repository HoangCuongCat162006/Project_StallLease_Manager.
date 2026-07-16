package com.stalllease.manager.publicsite.dto;

import com.stalllease.manager.publicsite.entity.PublicInquiryStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PublicLeaseInquiryStatusRequest(
        @NotNull(message = "Trạng thái không được để trống")
        PublicInquiryStatus status,

        @Size(max = 2000, message = "Ghi chú không được vượt quá 2000 ký tự")
        String staffNote
) {
}
