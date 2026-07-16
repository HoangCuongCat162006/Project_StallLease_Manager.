package com.stalllease.manager.payment.vnpay;

import jakarta.validation.constraints.Pattern;

public record VnPayCreateRequest(
        @Pattern(regexp = "^[A-Za-z0-9_-]{2,20}$", message = "Mã ngân hàng VNPay không hợp lệ")
        String bankCode,

        @Pattern(regexp = "^(vn|en)$", message = "Ngôn ngữ VNPay chỉ nhận vn hoặc en")
        String locale
) {
}
