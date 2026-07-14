package com.stalllease.manager.tenant.controller;

import com.stalllease.manager.tenant.dto.TenantDocumentResponse;
import com.stalllease.manager.tenant.dto.TenantProfileResponse;
import com.stalllease.manager.tenant.dto.TenantProfileUpdateRequest;
import com.stalllease.manager.tenant.entity.TenantDocumentType;
import com.stalllease.manager.tenant.service.TenantService;
import com.stalllease.manager.tenant.service.TenantService.TenantDocumentFile;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/tenant")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping("/profile")
    public TenantProfileResponse profile(Principal principal) {
        return tenantService.getMyProfile(principal.getName());
    }

    @PutMapping("/profile")
    public TenantProfileResponse updateProfile(
            Principal principal,
            @Valid @RequestBody TenantProfileUpdateRequest request
    ) {
        return tenantService.updateMyProfile(principal.getName(), request);
    }

    @GetMapping("/documents")
    public List<TenantDocumentResponse> documents(Principal principal) {
        return tenantService.getMyDocuments(principal.getName());
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public TenantDocumentResponse uploadDocument(
            Principal principal,
            @RequestParam TenantDocumentType documentType,
            @RequestPart("file") MultipartFile file
    ) {
        return tenantService.uploadDocument(principal.getName(), documentType, file);
    }

    @GetMapping("/documents/{id}/download")
    public ResponseEntity<Resource> downloadDocument(Principal principal, @PathVariable Long id) {
        TenantDocumentFile documentFile = tenantService.getMyDocumentFile(principal.getName(), id);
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
