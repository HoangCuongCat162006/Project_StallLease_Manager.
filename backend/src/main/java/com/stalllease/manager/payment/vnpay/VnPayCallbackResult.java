package com.stalllease.manager.payment.vnpay;

import com.stalllease.manager.payment.entity.PaymentType;

public record VnPayCallbackResult(
        String merchantCode,
        String message,
        boolean successful,
        String transactionReference,
        PaymentType paymentType,
        Long paymentId
) {
}
