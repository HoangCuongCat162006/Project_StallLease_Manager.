package com.stalllease.manager.billing.dto;

import java.math.BigDecimal;

public record MonthlyRevenueSummary(
        String billingPeriod,
        long invoiceCount,
        long paidInvoices,
        long unpaidInvoices,
        long overdueInvoices,
        BigDecimal billedAmount,
        BigDecimal paidAmount,
        BigDecimal outstandingAmount
) {
}
