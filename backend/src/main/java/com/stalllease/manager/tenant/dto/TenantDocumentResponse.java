package com.stalllease.manager.tenant.dto;

import com.stalllease.manager.tenant.entity.TenantDocument;
import com.stalllease.manager.tenant.entity.TenantDocumentType;
import java.time.LocalDateTime;

public record TenantDocumentResponse(
        Long id,
        TenantDocumentType documentType,
        String originalFileName,
        String contentType,
        long fileSize,
        String downloadUrl,
        LocalDateTime uploadedAt
) {
    public static TenantDocumentResponse from(TenantDocument document) {
        return new TenantDocumentResponse(
                document.getId(),
                document.getDocumentType(),
                document.getOriginalFileName(),
                document.getContentType(),
                document.getFileSize(),
                "/api/tenant/documents/" + document.getId() + "/download",
                document.getCreatedAt()
        );
    }
}
