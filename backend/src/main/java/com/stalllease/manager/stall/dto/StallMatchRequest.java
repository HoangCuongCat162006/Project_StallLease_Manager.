package com.stalllease.manager.stall.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record StallMatchRequest(
        @NotBlank(message = "Ngành hàng không được để trống")
        String businessLine,

        @NotNull(message = "Ngân sách thuê tháng không được để trống")
        @DecimalMin(value = "1000000", message = "Ngân sách thuê tháng cần tối thiểu 1.000.000 VND")
        BigDecimal maxMonthlyBudget,

        @DecimalMin(value = "1", message = "Diện tích tối thiểu phải lớn hơn 0")
        BigDecimal minSizeM2,

        String preferredAreaCode,

        boolean highTrafficPriority,

        boolean includeReserved
) {
}
