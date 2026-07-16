package com.stalllease.manager.contract.controller;

import com.stalllease.manager.contract.dto.LeaseContractCreateRequest;
import com.stalllease.manager.contract.dto.LeaseContractRenewRequest;
import com.stalllease.manager.contract.dto.LeaseContractResponse;
import com.stalllease.manager.contract.dto.LeaseContractTerminateRequest;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.service.LeaseContractService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/contracts")
public class AdminLeaseContractController {

    private final LeaseContractService leaseContractService;

    public AdminLeaseContractController(LeaseContractService leaseContractService) {
        this.leaseContractService = leaseContractService;
    }

    @GetMapping
    public List<LeaseContractResponse> contracts(
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(required = false) Integer expiringWithinDays
    ) {
        return leaseContractService.findAdminContracts(status, expiringWithinDays);
    }

    @PostMapping("/from-application/{applicationId}")
    public LeaseContractResponse createFromApplication(
            @PathVariable Long applicationId,
            Principal principal,
            @Valid @RequestBody LeaseContractCreateRequest request
    ) {
        return leaseContractService.createFromApplication(applicationId, principal.getName(), request);
    }

    @PatchMapping("/{contractId}/renew")
    public LeaseContractResponse renewContract(
            @PathVariable Long contractId,
            Principal principal,
            @Valid @RequestBody LeaseContractRenewRequest request
    ) {
        return leaseContractService.renewContract(contractId, principal.getName(), request);
    }

    @PatchMapping("/{contractId}/terminate")
    public LeaseContractResponse terminateContract(
            @PathVariable Long contractId,
            Principal principal,
            @Valid @RequestBody LeaseContractTerminateRequest request
    ) {
        return leaseContractService.terminateContract(contractId, principal.getName(), request);
    }
}
