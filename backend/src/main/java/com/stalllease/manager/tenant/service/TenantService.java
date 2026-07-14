package com.stalllease.manager.tenant.service;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.tenant.dto.TenantDocumentResponse;
import com.stalllease.manager.tenant.dto.TenantProfileResponse;
import com.stalllease.manager.tenant.dto.TenantProfileUpdateRequest;
import com.stalllease.manager.tenant.entity.TenantDocument;
import com.stalllease.manager.tenant.entity.TenantDocumentType;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import com.stalllease.manager.tenant.repository.TenantDocumentRepository;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TenantService {

    private static final Set<String> ALLOWED_DOCUMENT_EXTENSIONS = Set.of(".pdf", ".jpg", ".jpeg", ".png");
    private static final Set<String> ALLOWED_DOCUMENT_CONTENT_TYPES = Set.of("application/pdf", "image/jpeg", "image/png");

    private final UserRepository userRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final TenantDocumentRepository tenantDocumentRepository;
    private final Path uploadRoot;

    public TenantService(
            UserRepository userRepository,
            TenantProfileRepository tenantProfileRepository,
            TenantDocumentRepository tenantDocumentRepository,
            @Value("${app.upload.dir:uploads}") String uploadDir
    ) {
        this.userRepository = userRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.tenantDocumentRepository = tenantDocumentRepository;
        this.uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public TenantProfileResponse getMyProfile(String email) {
        return TenantProfileResponse.from(getOrCreateProfile(email));
    }

    @Transactional
    public TenantProfileResponse updateMyProfile(String email, TenantProfileUpdateRequest request) {
        TenantProfile profile = getOrCreateProfile(email);
        profile.setTenantType(request.tenantType());
        profile.setDisplayName(request.displayName().trim());
        profile.setPhone(blankToNull(request.phone()));
        profile.setAddress(blankToNull(request.address()));
        profile.setBusinessName(blankToNull(request.businessName()));
        profile.setTaxCode(blankToNull(request.taxCode()));
        profile.setBusinessLine(blankToNull(request.businessLine()));
        profile.setNotes(blankToNull(request.notes()));
        profile.setVerificationStatus(TenantVerificationStatus.PENDING_REVIEW);
        return TenantProfileResponse.from(profile);
    }

    @Transactional
    public List<TenantDocumentResponse> getMyDocuments(String email) {
        TenantProfile profile = getOrCreateProfile(email);
        return tenantDocumentRepository.findByTenantProfileOrderByIdDesc(profile).stream()
                .map(TenantDocumentResponse::from)
                .toList();
    }

    @Transactional
    public TenantDocumentResponse uploadDocument(String email, TenantDocumentType documentType, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File tải lên không được để trống");
        }

        TenantProfile profile = getOrCreateProfile(email);
        String originalFileName = sanitizeFileName(file.getOriginalFilename());
        String extension = extensionOf(originalFileName);
        validateDocumentFile(file, extension);
        String storedFileName = UUID.randomUUID() + extension;
        Path profileFolder = uploadRoot.resolve("tenant-documents").resolve(String.valueOf(profile.getId())).normalize();
        Path target = profileFolder.resolve(storedFileName).normalize();

        if (!target.startsWith(profileFolder)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đường dẫn file không hợp lệ");
        }

        try {
            Files.createDirectories(profileFolder);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không lưu được file tải lên");
        }

        TenantDocument document = tenantDocumentRepository.save(new TenantDocument(
                profile,
                documentType,
                originalFileName,
                storedFileName,
                target.toString(),
                normalizedContentType(file.getContentType()),
                file.getSize()
        ));
        profile.setVerificationStatus(TenantVerificationStatus.PENDING_REVIEW);
        return TenantDocumentResponse.from(document);
    }

    @Transactional
    public TenantDocumentFile getMyDocumentFile(String email, Long documentId) {
        TenantProfile profile = getOrCreateProfile(email);
        TenantDocument document = tenantDocumentRepository.findByIdAndTenantProfile(documentId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài liệu"));
        Path filePath = resolveStoredPath(document);

        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File không còn tồn tại");
            }
            return new TenantDocumentFile(document, resource);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Không đọc được file");
        }
    }

    private TenantProfile getOrCreateProfile(String email) {
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
        return tenantProfileRepository.findByUser(user)
                .orElseGet(() -> tenantProfileRepository.save(new TenantProfile(user)));
    }

    private void validateDocumentFile(MultipartFile file, String extension) {
        if (!ALLOWED_DOCUMENT_EXTENSIONS.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ hỗ trợ file PDF, JPG hoặc PNG");
        }

        String contentType = normalizedContentType(file.getContentType());
        if (contentType != null && !ALLOWED_DOCUMENT_CONTENT_TYPES.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Định dạng file không hợp lệ");
        }
    }

    private Path resolveStoredPath(TenantDocument document) {
        Path filePath = Path.of(document.getStoragePath()).toAbsolutePath().normalize();
        if (!filePath.startsWith(uploadRoot)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đường dẫn file không hợp lệ");
        }
        return filePath;
    }

    private String normalizedContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return null;
        }
        return contentType.trim().toLowerCase(Locale.ROOT);
    }

    private String sanitizeFileName(String fileName) {
        String fallback = "document";
        if (fileName == null || fileName.isBlank()) {
            return fallback;
        }
        String sanitized = Path.of(fileName).getFileName().toString()
                .replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isBlank() ? fallback : sanitized;
    }

    private String extensionOf(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex).toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record TenantDocumentFile(TenantDocument document, Resource resource) {
    }
}
