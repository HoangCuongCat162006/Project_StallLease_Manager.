package com.stalllease.manager.tenant.dto;

import com.stalllease.manager.tenant.entity.TenantDocument;
import com.stalllease.manager.tenant.entity.TenantDocumentType;
import java.time.LocalDateTime;

public record AdminTenantDocumentResponse(
        Long id,
        TenantDocumentType documentType,
        String originalFileName,
        String contentType,
        long fileSize,
        String downloadUrl,
        LocalDateTime uploadedAt
) {
    public static AdminTenantDocumentResponse from(Long profileId, TenantDocument document) {
        return new AdminTenantDocumentResponse(
                document.getId(),
                document.getDocumentType(),
                document.getOriginalFileName(),
                document.getContentType(),
                document.getFileSize(),
                "/api/admin/tenants/" + profileId + "/documents/" + document.getId() + "/download",
                document.getCreatedAt()
        );
    }
}
