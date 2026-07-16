package com.stalllease.manager.support.dto;

import com.stalllease.manager.support.entity.SupportPriority;
import com.stalllease.manager.support.entity.SupportStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SupportRequestUpdateRequest(
        @NotNull(message = "Trạng thái là bắt buộc") SupportStatus status,
        @NotNull(message = "Mức ưu tiên là bắt buộc") SupportPriority priority,
        @Size(max = 4000, message = "Ghi chú không được vượt quá 4000 ký tự") String staffNote
) {
}
