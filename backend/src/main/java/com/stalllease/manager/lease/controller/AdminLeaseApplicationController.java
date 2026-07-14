package com.stalllease.manager.lease.controller;

import com.stalllease.manager.lease.dto.LeaseApplicationResponse;
import com.stalllease.manager.lease.dto.LeaseApplicationReviewRequest;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.service.LeaseApplicationService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/applications")
public class AdminLeaseApplicationController {

    private final LeaseApplicationService leaseApplicationService;

    public AdminLeaseApplicationController(LeaseApplicationService leaseApplicationService) {
        this.leaseApplicationService = leaseApplicationService;
    }

    @GetMapping
    public List<LeaseApplicationResponse> applications(
            @RequestParam(required = false) LeaseApplicationStatus status
    ) {
        return leaseApplicationService.findAdminApplications(status);
    }

    @PatchMapping("/{id}/review")
    public LeaseApplicationResponse review(
            @PathVariable Long id,
            Principal principal,
            @Valid @RequestBody LeaseApplicationReviewRequest request
    ) {
        return leaseApplicationService.review(id, principal.getName(), request);
    }
}
