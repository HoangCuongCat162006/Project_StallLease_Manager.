package com.stalllease.manager.tenant.dto;

import com.stalllease.manager.billing.dto.RentInvoiceResponse;
import com.stalllease.manager.contract.dto.LeaseContractResponse;
import java.math.BigDecimal;
import java.util.List;

public record TenantDashboardSummaryResponse(
        TenantProfileResponse profile,
        long documentCount,
        long activeContracts,
        long expiringContracts,
        long pendingApplications,
        long depositPendingApplications,
        long unpaidInvoices,
        long overdueInvoices,
        BigDecimal unpaidAmount,
        BigDecimal overdueAmount,
        BigDecimal monthlyRentTotal,
        long unreadNotifications,
        LeaseContractResponse currentContract,
        RentInvoiceResponse nextInvoice,
        List<TenantDashboardActionResponse> actions
) {
}
