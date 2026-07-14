package com.stalllease.manager.billing.controller;

import com.stalllease.manager.billing.dto.RevenueReportResponse;
import com.stalllease.manager.billing.service.RentInvoiceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminRevenueReportController {

    private final RentInvoiceService rentInvoiceService;

    public AdminRevenueReportController(RentInvoiceService rentInvoiceService) {
        this.rentInvoiceService = rentInvoiceService;
    }

    @GetMapping("/revenue")
    public RevenueReportResponse revenue(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to
    ) {
        return rentInvoiceService.revenueReport(from, to);
    }
}
