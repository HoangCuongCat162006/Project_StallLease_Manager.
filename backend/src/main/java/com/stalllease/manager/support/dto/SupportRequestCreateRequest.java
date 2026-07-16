package com.stalllease.manager.support.dto;

import com.stalllease.manager.support.entity.SupportCategory;
import com.stalllease.manager.support.entity.SupportPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SupportRequestCreateRequest(
        @NotNull(message = "Nhóm hỗ trợ là bắt buộc") SupportCategory category,
        @NotNull(message = "Mức ưu tiên là bắt buộc") SupportPriority priority,
        @NotBlank(message = "Tiêu đề là bắt buộc")
        @Size(max = 160, message = "Tiêu đề không được vượt quá 160 ký tự") String subject,
        @NotBlank(message = "Nội dung là bắt buộc")
        @Size(max = 4000, message = "Nội dung không được vượt quá 4000 ký tự") String description
) {
}
