package com.stalllease.manager.billing.controller;

import com.stalllease.manager.billing.dto.MockRentPaymentRequest;
import com.stalllease.manager.billing.dto.RentInvoiceResponse;
import com.stalllease.manager.billing.service.RentInvoiceService;
import com.stalllease.manager.billing.service.RentInvoiceService.InvoiceFile;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/rent-invoices")
public class TenantRentInvoiceController {

    private final RentInvoiceService rentInvoiceService;

    public TenantRentInvoiceController(RentInvoiceService rentInvoiceService) {
        this.rentInvoiceService = rentInvoiceService;
    }

    @GetMapping
    public List<RentInvoiceResponse> invoices(Principal principal) {
        return rentInvoiceService.findMyInvoices(principal.getName());
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(Principal principal, @PathVariable Long id) {
        InvoiceFile file = rentInvoiceService.getMyInvoiceFile(principal.getName(), id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.fileName())
                        .build()
                        .toString())
                .body(file.content());
    }

    @PostMapping("/{id}/mock-pay")
    public RentInvoiceResponse pay(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody MockRentPaymentRequest request
    ) {
        return rentInvoiceService.payMyInvoice(principal.getName(), id, request);
    }
}
