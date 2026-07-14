package com.stalllease.manager.payment.dto;

import jakarta.validation.constraints.Size;

public record MockDepositPaymentRequest(
        @Size(max = 160, message = "Tên người thanh toán tối đa 160 ký tự")
        String payerName,

        @Size(max = 500, message = "Ghi chú thanh toán tối đa 500 ký tự")
        String note
) {
}
