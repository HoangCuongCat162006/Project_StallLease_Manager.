package com.stalllease.manager.payment.vnpay;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class VnPayProperties {

    private final boolean enabled;
    private final String tmnCode;
    private final String hashSecret;
    private final String paymentUrl;
    private final String returnUrl;
    private final String frontendReturnUrl;
    private final int expiryMinutes;

    public VnPayProperties(
            @Value("${app.payment.vnpay.enabled:false}") boolean enabled,
            @Value("${app.payment.vnpay.tmn-code:}") String tmnCode,
            @Value("${app.payment.vnpay.hash-secret:}") String hashSecret,
            @Value("${app.payment.vnpay.payment-url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}") String paymentUrl,
            @Value("${app.payment.vnpay.return-url:http://localhost:8080/api/payments/vnpay/return}") String returnUrl,
            @Value("${app.payment.vnpay.frontend-return-url:http://localhost:5173/payment/vnpay/return}") String frontendReturnUrl,
            @Value("${app.payment.vnpay.expiry-minutes:15}") int expiryMinutes
    ) {
        this.enabled = enabled;
        this.tmnCode = tmnCode == null ? "" : tmnCode.trim();
        this.hashSecret = hashSecret == null ? "" : hashSecret.trim();
        this.paymentUrl = paymentUrl;
        this.returnUrl = returnUrl;
        this.frontendReturnUrl = frontendReturnUrl;
        this.expiryMinutes = Math.max(5, Math.min(expiryMinutes, 60));
    }

    public boolean configured() {
        return enabled && !tmnCode.isBlank() && !hashSecret.isBlank();
    }

    public String tmnCode() {
        return tmnCode;
    }

    public String hashSecret() {
        return hashSecret;
    }

    public String paymentUrl() {
        return paymentUrl;
    }

    public String returnUrl() {
        return returnUrl;
    }

    public String frontendReturnUrl() {
        return frontendReturnUrl;
    }

    public int expiryMinutes() {
        return expiryMinutes;
    }
}
