package com.stalllease.manager.tenant.controller;

import com.stalllease.manager.tenant.dto.TenantDashboardSummaryResponse;
import com.stalllease.manager.tenant.service.TenantDashboardService;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/dashboard")
public class TenantDashboardController {

    private final TenantDashboardService tenantDashboardService;

    public TenantDashboardController(TenantDashboardService tenantDashboardService) {
        this.tenantDashboardService = tenantDashboardService;
    }

    @GetMapping("/summary")
    public TenantDashboardSummaryResponse summary(Principal principal) {
        return tenantDashboardService.summary(principal.getName());
    }
}
