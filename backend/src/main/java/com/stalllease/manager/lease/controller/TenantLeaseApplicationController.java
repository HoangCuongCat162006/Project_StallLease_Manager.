package com.stalllease.manager.lease.controller;

import com.stalllease.manager.lease.dto.LeaseApplicationCreateRequest;
import com.stalllease.manager.lease.dto.LeaseApplicationResponse;
import com.stalllease.manager.lease.service.LeaseApplicationService;
import com.stalllease.manager.payment.dto.MockDepositPaymentRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/applications")
public class TenantLeaseApplicationController {

    private final LeaseApplicationService leaseApplicationService;

    public TenantLeaseApplicationController(LeaseApplicationService leaseApplicationService) {
        this.leaseApplicationService = leaseApplicationService;
    }

    @GetMapping
    public List<LeaseApplicationResponse> applications(Principal principal) {
        return leaseApplicationService.findMyApplications(principal.getName());
    }

    @PostMapping
    public LeaseApplicationResponse create(
            Principal principal,
            @Valid @RequestBody LeaseApplicationCreateRequest request
    ) {
        return leaseApplicationService.create(principal.getName(), request);
    }

    @PostMapping("/{id}/deposit/mock-pay")
    public LeaseApplicationResponse payDeposit(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody MockDepositPaymentRequest request
    ) {
        return leaseApplicationService.payDeposit(principal.getName(), id, request);
    }
}
