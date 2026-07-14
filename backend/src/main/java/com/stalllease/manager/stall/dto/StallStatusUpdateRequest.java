package com.stalllease.manager.stall.dto;

import com.stalllease.manager.stall.entity.StallStatus;
import jakarta.validation.constraints.NotNull;

public record StallStatusUpdateRequest(
        @NotNull(message = "Trạng thái gian hàng không được để trống")
        StallStatus status
) {
}
