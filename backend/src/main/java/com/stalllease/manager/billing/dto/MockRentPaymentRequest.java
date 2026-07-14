package com.stalllease.manager.billing.dto;

import jakarta.validation.constraints.Size;

public record MockRentPaymentRequest(
        @Size(max = 160, message = "Tên người thanh toán tối đa 160 ký tự")
        String payerName,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {
}
