package com.stalllease.manager.payment.vnpay;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api")
public class VnPayController {

    private final VnPayPaymentService vnPayPaymentService;
    private final VnPayProperties properties;

    public VnPayController(VnPayPaymentService vnPayPaymentService, VnPayProperties properties) {
        this.vnPayPaymentService = vnPayPaymentService;
        this.properties = properties;
    }

    @PostMapping("/tenant/applications/{id}/deposit/vnpay")
    public VnPayPaymentResponse createDepositPayment(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody(required = false) VnPayCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return vnPayPaymentService.createDepositPayment(
                principal.getName(),
                id,
                request,
                clientIp(servletRequest)
        );
    }

    @PostMapping("/tenant/rent-invoices/{id}/vnpay")
    public VnPayPaymentResponse createInvoicePayment(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody(required = false) VnPayCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return vnPayPaymentService.createInvoicePayment(
                principal.getName(),
                id,
                request,
                clientIp(servletRequest)
        );
    }

    @GetMapping("/payments/vnpay/ipn")
    public Map<String, String> ipn(@RequestParam Map<String, String> parameters) {
        VnPayCallbackResult result = vnPayPaymentService.processCallback(parameters);
        Map<String, String> response = new LinkedHashMap<>();
        response.put("RspCode", result.merchantCode());
        response.put("Message", result.message());
        return response;
    }

    @GetMapping("/payments/vnpay/return")
    public ResponseEntity<Void> paymentReturn(@RequestParam Map<String, String> parameters) {
        VnPayCallbackResult result = vnPayPaymentService.processCallback(parameters);
        URI redirect = UriComponentsBuilder.fromUriString(properties.frontendReturnUrl())
                .queryParam("status", result.successful() ? "success" : "failed")
                .queryParam("reference", value(result.transactionReference()))
                .queryParam("type", result.paymentType() == null ? "" : result.paymentType().name())
                .queryParam("paymentId", result.paymentId() == null ? "" : result.paymentId())
                .queryParam("message", result.message())
                .build()
                .encode()
                .toUri();
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, redirect.toString())
                .build();
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return forwarded == null || forwarded.isBlank() ? request.getRemoteAddr() : forwarded;
    }

    private String value(String value) {
        return value == null ? "" : value;
    }
}
