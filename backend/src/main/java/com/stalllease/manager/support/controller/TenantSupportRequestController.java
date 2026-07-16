package com.stalllease.manager.support.controller;

import com.stalllease.manager.support.dto.SupportRequestCreateRequest;
import com.stalllease.manager.support.dto.SupportRequestResponse;
import com.stalllease.manager.support.service.SupportRequestService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/support-requests")
public class TenantSupportRequestController {

    private final SupportRequestService supportRequestService;

    public TenantSupportRequestController(SupportRequestService supportRequestService) {
        this.supportRequestService = supportRequestService;
    }

    @GetMapping
    public List<SupportRequestResponse> requests(Principal principal) {
        return supportRequestService.findMyRequests(principal.getName());
    }

    @PostMapping
    public SupportRequestResponse create(
            Principal principal,
            @Valid @RequestBody SupportRequestCreateRequest request
    ) {
        return supportRequestService.create(principal.getName(), request);
    }
}
