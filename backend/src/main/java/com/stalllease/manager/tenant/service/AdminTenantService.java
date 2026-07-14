package com.stalllease.manager.tenant.service;

import com.stalllease.manager.tenant.dto.AdminTenantDocumentResponse;
import com.stalllease.manager.tenant.dto.AdminTenantProfileResponse;
import com.stalllease.manager.tenant.dto.TenantVerificationUpdateRequest;
import com.stalllease.manager.tenant.entity.TenantDocument;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import com.stalllease.manager.tenant.repository.TenantDocumentRepository;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminTenantService {

    private final TenantProfileRepository tenantProfileRepository;
    private final TenantDocumentRepository tenantDocumentRepository;
    private final Path uploadRoot;

    public AdminTenantService(
            TenantProfileRepository tenantProfileRepository,
            TenantDocumentRepository tenantDocumentRepository,
            @Value("${app.upload.dir:uploads}") String uploadDir
    ) {
        this.tenantProfileRepository = tenantProfileRepository;
        this.tenantDocumentRepository = tenantDocumentRepository;
        this.uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<AdminTenantProfileResponse> findProfiles(TenantVerificationStatus status, String search) {
        String normalizedSearch = search == null || search.isBlank() ? null : search.trim();
        return tenantProfileRepository.findAdminProfiles(status, normalizedSearch).stream()
                .map(profile -> AdminTenantProfileResponse.from(
                        profile,
                        tenantDocumentRepository.countByTenantProfile(profile)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminTenantDocumentResponse> findDocuments(Long profileId) {
        TenantProfile profile = getProfile(profileId);
        return tenantDocumentRepository.findByTenantProfileOrderByIdDesc(profile).stream()
                .map(document -> AdminTenantDocumentResponse.from(profile.getId(), document))
                .toList();
    }

    @Transactional
    public AdminTenantProfileResponse updateVerification(Long profileId, TenantVerificationUpdateRequest request) {
        TenantProfile profile = getProfile(profileId);
        profile.setVerificationStatus(request.verificationStatus());
        if (request.notes() != null) {
            profile.setNotes(blankToNull(request.notes()));
        }
        long documentCount = tenantDocumentRepository.countByTenantProfile(profile);
        return AdminTenantProfileResponse.from(profile, documentCount);
    }

    @Transactional(readOnly = true)
    public AdminTenantDocumentFile getDocumentFile(Long profileId, Long documentId) {
        TenantProfile profile = getProfile(profileId);
        TenantDocument document = tenantDocumentRepository.findByIdAndTenantProfile(documentId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài liệu"));
        Path filePath = resolveStoredPath(document);

        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File không còn tồn tại");
            }
            return new AdminTenantDocumentFile(document, resource);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không đọc được file");
        }
    }

    private TenantProfile getProfile(Long profileId) {
        return tenantProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ khách thuê"));
    }

    private Path resolveStoredPath(TenantDocument document) {
        Path filePath = Path.of(document.getStoragePath()).toAbsolutePath().normalize();
        if (!filePath.startsWith(uploadRoot)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đường dẫn file không hợp lệ");
        }
        return filePath;
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record AdminTenantDocumentFile(TenantDocument document, Resource resource) {
    }
}
