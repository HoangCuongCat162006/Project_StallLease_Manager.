package com.stalllease.manager.publicsite.dto;

import com.stalllease.manager.publicsite.entity.PublicInquiryStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PublicLeaseInquiryResponse(
        Long id,
        Long stallId,
        String stallCode,
        String stallName,
        String fullName,
        String email,
        String phone,
        String businessLine,
        LocalDate desiredStartDate,
        String message,
        PublicInquiryStatus status,
        String staffNote,
        LocalDateTime createdAt
) {
}
