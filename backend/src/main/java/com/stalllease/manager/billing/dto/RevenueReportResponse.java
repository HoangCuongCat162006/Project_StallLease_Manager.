package com.stalllease.manager.billing.dto;

import java.math.BigDecimal;
import java.util.List;

public record RevenueReportResponse(
        String fromPeriod,
        String toPeriod,
        long invoiceCount,
        long paidInvoices,
        long unpaidInvoices,
        long overdueInvoices,
        BigDecimal billedAmount,
        BigDecimal paidAmount,
        BigDecimal outstandingAmount,
        BigDecimal collectionRate,
        List<MonthlyRevenueSummary> months
) {
}
