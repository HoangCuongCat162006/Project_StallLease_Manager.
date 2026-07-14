package com.stalllease.manager.lease.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record LeaseApplicationCreateRequest(
        @NotNull(message = "Vui lòng chọn gian hàng cần thuê")
        Long stallId,

        @NotNull(message = "Vui lòng chọn ngày bắt đầu thuê")
        @FutureOrPresent(message = "Ngày bắt đầu thuê không được nằm trong quá khứ")
        LocalDate startDate,

        @NotNull(message = "Vui lòng chọn ngày kết thúc thuê")
        LocalDate endDate,

        @NotBlank(message = "Ngành hàng không được để trống")
        @Size(max = 160, message = "Ngành hàng tối đa 160 ký tự")
        String businessLine,

        @Size(max = 2000, message = "Ghi chú tối đa 2000 ký tự")
        String note
) {
}
