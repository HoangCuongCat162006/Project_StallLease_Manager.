package com.stalllease.manager.tenant.controller;

import com.stalllease.manager.tenant.dto.AdminTenantDocumentResponse;
import com.stalllease.manager.tenant.dto.AdminTenantProfileResponse;
import com.stalllease.manager.tenant.dto.TenantVerificationUpdateRequest;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import com.stalllease.manager.tenant.service.AdminTenantService;
import com.stalllease.manager.tenant.service.AdminTenantService.AdminTenantDocumentFile;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/tenants")
public class AdminTenantController {

    private final AdminTenantService adminTenantService;

    public AdminTenantController(AdminTenantService adminTenantService) {
        this.adminTenantService = adminTenantService;
    }

    @GetMapping
    public List<AdminTenantProfileResponse> tenants(
            @RequestParam(required = false) TenantVerificationStatus status,
            @RequestParam(required = false) String search
    ) {
        return adminTenantService.findProfiles(status, search);
    }

    @GetMapping("/{profileId}/documents")
    public List<AdminTenantDocumentResponse> documents(@PathVariable Long profileId) {
        return adminTenantService.findDocuments(profileId);
    }

    @PatchMapping("/{profileId}/verification")
    public AdminTenantProfileResponse updateVerification(
            @PathVariable Long profileId,
            @Valid @RequestBody TenantVerificationUpdateRequest request
    ) {
        return adminTenantService.updateVerification(profileId, request);
    }

    @GetMapping("/{profileId}/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long profileId,
            @PathVariable Long documentId
    ) {
        AdminTenantDocumentFile documentFile = adminTenantService.getDocumentFile(profileId, documentId);
        String contentType = documentFile.document().getContentType() == null
                ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                : documentFile.document().getContentType();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(documentFile.document().getOriginalFileName())
                        .build()
                        .toString())
                .body(documentFile.resource());
    }
}
