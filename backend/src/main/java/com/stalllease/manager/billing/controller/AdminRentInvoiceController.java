package com.stalllease.manager.billing.controller;

import com.stalllease.manager.billing.dto.RentInvoiceCreateRequest;
import com.stalllease.manager.billing.dto.RentInvoiceCancelRequest;
import com.stalllease.manager.billing.dto.RentInvoiceResponse;
import com.stalllease.manager.billing.service.RentInvoiceService;
import com.stalllease.manager.payment.entity.PaymentStatus;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/rent-invoices")
public class AdminRentInvoiceController {

    private final RentInvoiceService rentInvoiceService;

    public AdminRentInvoiceController(RentInvoiceService rentInvoiceService) {
        this.rentInvoiceService = rentInvoiceService;
    }

    @GetMapping
    public List<RentInvoiceResponse> invoices(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) String billingPeriod
    ) {
        return rentInvoiceService.findAdminInvoices(status, billingPeriod);
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> exportCsv(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) String billingPeriod
    ) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=rent-invoices.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(rentInvoiceService.exportAdminInvoicesCsv(status, billingPeriod));
    }

    @PostMapping("/contracts/{contractId}")
    public RentInvoiceResponse createForContract(
            @PathVariable Long contractId,
            @Valid @RequestBody RentInvoiceCreateRequest request
    ) {
        return rentInvoiceService.createForContract(contractId, request);
    }

    @PatchMapping("/{invoiceId}/cancel")
    public RentInvoiceResponse cancelInvoice(
            @PathVariable Long invoiceId,
            @Valid @RequestBody RentInvoiceCancelRequest request
    ) {
        return rentInvoiceService.cancelInvoice(invoiceId, request);
    }

    @PostMapping("/generate-current-month")
    public List<RentInvoiceResponse> generateCurrentMonth() {
        return rentInvoiceService.generateCurrentMonthForActiveContracts();
    }
}
