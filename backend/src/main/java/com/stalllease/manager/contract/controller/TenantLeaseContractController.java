package com.stalllease.manager.contract.controller;

import com.stalllease.manager.contract.dto.LeaseContractResponse;
import com.stalllease.manager.contract.service.LeaseContractService;
import com.stalllease.manager.contract.service.LeaseContractService.ContractFile;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/contracts")
public class TenantLeaseContractController {

    private final LeaseContractService leaseContractService;

    public TenantLeaseContractController(LeaseContractService leaseContractService) {
        this.leaseContractService = leaseContractService;
    }

    @GetMapping
    public List<LeaseContractResponse> contracts(Principal principal) {
        return leaseContractService.findMyContracts(principal.getName());
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(Principal principal, @PathVariable Long id) {
        ContractFile file = leaseContractService.getMyContractFile(principal.getName(), id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.fileName())
                        .build()
                        .toString())
                .body(file.content());
    }
}
