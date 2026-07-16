package com.stalllease.manager.support.controller;

import com.stalllease.manager.support.dto.SupportRequestResponse;
import com.stalllease.manager.support.dto.SupportRequestUpdateRequest;
import com.stalllease.manager.support.entity.SupportCategory;
import com.stalllease.manager.support.entity.SupportPriority;
import com.stalllease.manager.support.entity.SupportStatus;
import com.stalllease.manager.support.service.SupportRequestService;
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
@RequestMapping("/api/admin/support-requests")
public class AdminSupportRequestController {

    private final SupportRequestService supportRequestService;

    public AdminSupportRequestController(SupportRequestService supportRequestService) {
        this.supportRequestService = supportRequestService;
    }

    @GetMapping
    public List<SupportRequestResponse> requests(
            @RequestParam(required = false) SupportStatus status,
            @RequestParam(required = false) SupportCategory category,
            @RequestParam(required = false) SupportPriority priority
    ) {
        return supportRequestService.findAdminRequests(status, category, priority);
    }

    @PatchMapping("/{requestId}")
    public SupportRequestResponse update(
            @PathVariable Long requestId,
            Principal principal,
            @Valid @RequestBody SupportRequestUpdateRequest request
    ) {
        return supportRequestService.update(requestId, principal.getName(), request);
    }
}
