package com.stalllease.manager.publicsite.controller;

import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryResponse;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryStatusRequest;
import com.stalllease.manager.publicsite.entity.PublicInquiryStatus;
import com.stalllease.manager.publicsite.service.PublicEngagementService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/public-inquiries")
public class AdminPublicInquiryController {

    private final PublicEngagementService engagementService;

    public AdminPublicInquiryController(PublicEngagementService engagementService) {
        this.engagementService = engagementService;
    }

    @GetMapping
    public List<PublicLeaseInquiryResponse> inquiries(
            @RequestParam(required = false) PublicInquiryStatus status
    ) {
        return engagementService.findInquiries(status);
    }

    @PatchMapping("/{id}")
    public PublicLeaseInquiryResponse update(
            @PathVariable Long id,
            @Valid @RequestBody PublicLeaseInquiryStatusRequest request
    ) {
        return engagementService.updateInquiry(id, request);
    }
}
