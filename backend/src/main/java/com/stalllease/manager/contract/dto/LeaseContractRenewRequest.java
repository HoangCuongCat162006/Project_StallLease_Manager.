package com.stalllease.manager.contract.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LeaseContractRenewRequest(
        @NotNull(message = "Ngày kết thúc mới là bắt buộc")
        @Future(message = "Ngày kết thúc mới phải ở tương lai")
        LocalDate newEndDate,

        @Positive(message = "Giá thuê tháng phải lớn hơn 0")
        BigDecimal monthlyRent,

        String terms
) {
}
