package com.stalllease.manager.dashboard.dto;

import java.math.BigDecimal;

public record DashboardSummaryResponse(
        long totalStalls,
        long availableStalls,
        long reservedStalls,
        long occupiedStalls,
        long maintenanceStalls,
        BigDecimal monthlyPotentialRevenue,
        long pendingApplications,
        long depositPendingApplications,
        long depositPaidApplications,
        BigDecimal depositPendingAmount,
        BigDecimal depositPaidAmount,
        long rentUnpaidInvoices,
        long rentOverdueInvoices,
        BigDecimal rentUnpaidAmount,
        BigDecimal rentOverdueAmount,
        BigDecimal rentPaidAmount,
        long expiringSoonContracts,
        long expiredContracts
) {
}
