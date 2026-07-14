package com.stalllease.manager.lease.dto;

import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeaseApplicationReviewRequest(
        @NotNull(message = "Vui lòng chọn kết quả duyệt đơn")
        LeaseApplicationStatus status,

        @Size(max = 2000, message = "Ghi chú duyệt tối đa 2000 ký tự")
        String reviewNote
) {
}
