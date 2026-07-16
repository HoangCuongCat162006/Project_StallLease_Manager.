package com.stalllease.manager.support.dto;

import com.stalllease.manager.support.entity.SupportCategory;
import com.stalllease.manager.support.entity.SupportPriority;
import com.stalllease.manager.support.entity.SupportRequest;
import com.stalllease.manager.support.entity.SupportStatus;
import java.time.LocalDateTime;

public record SupportRequestResponse(
        Long id,
        Long tenantProfileId,
        String tenantDisplayName,
        String tenantEmail,
        SupportCategory category,
        SupportPriority priority,
        SupportStatus status,
        String subject,
        String description,
        String staffNote,
        String assignedToName,
        LocalDateTime resolvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static SupportRequestResponse from(SupportRequest request) {
        return new SupportRequestResponse(
                request.getId(),
                request.getTenantProfile().getId(),
                request.getTenantProfile().getDisplayName(),
                request.getTenantProfile().getUser().getEmail(),
                request.getCategory(),
                request.getPriority(),
                request.getStatus(),
                request.getSubject(),
                request.getDescription(),
                request.getStaffNote(),
                request.getAssignedTo() == null ? null : request.getAssignedTo().getFullName(),
                request.getResolvedAt(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
