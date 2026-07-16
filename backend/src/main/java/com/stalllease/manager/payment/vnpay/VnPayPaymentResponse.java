package com.stalllease.manager.payment.vnpay;

import java.time.LocalDateTime;

public record VnPayPaymentResponse(
        String paymentUrl,
        String transactionReference,
        LocalDateTime expiresAt,
        boolean sandbox,
        String message
) {
}
