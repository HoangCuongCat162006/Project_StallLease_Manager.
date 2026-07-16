package com.stalllease.manager.publicsite.controller;

import com.stalllease.manager.publicsite.dto.ChatbotMessageRequest;
import com.stalllease.manager.publicsite.dto.ChatbotMessageResponse;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryRequest;
import com.stalllease.manager.publicsite.dto.PublicLeaseInquiryResponse;
import com.stalllease.manager.publicsite.service.PublicEngagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicEngagementController {

    private final PublicEngagementService engagementService;

    public PublicEngagementController(PublicEngagementService engagementService) {
        this.engagementService = engagementService;
    }

    @PostMapping("/lease-inquiries")
    @ResponseStatus(HttpStatus.CREATED)
    public PublicLeaseInquiryResponse createInquiry(@Valid @RequestBody PublicLeaseInquiryRequest request) {
        return engagementService.createInquiry(request);
    }

    @PostMapping("/chatbot/messages")
    public ChatbotMessageResponse chatbot(@Valid @RequestBody ChatbotMessageRequest request) {
        return engagementService.answer(request.message());
    }
}
