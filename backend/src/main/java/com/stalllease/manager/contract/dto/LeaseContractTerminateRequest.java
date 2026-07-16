package com.stalllease.manager.contract.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LeaseContractTerminateRequest(
        @NotBlank(message = "Lý do chấm dứt hợp đồng là bắt buộc")
        @Size(max = 1000, message = "Lý do chấm dứt không được vượt quá 1000 ký tự")
        String reason
) {
}
