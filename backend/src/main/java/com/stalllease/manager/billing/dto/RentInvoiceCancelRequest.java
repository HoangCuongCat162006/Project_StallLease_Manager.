package com.stalllease.manager.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RentInvoiceCancelRequest(
        @NotBlank(message = "Lý do hủy hóa đơn là bắt buộc")
        @Size(max = 1000, message = "Lý do hủy không được vượt quá 1000 ký tự")
        String reason
) {
}
