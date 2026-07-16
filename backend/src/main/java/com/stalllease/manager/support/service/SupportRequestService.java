package com.stalllease.manager.support.service;

import com.stalllease.manager.auth.entity.AppUser;
import com.stalllease.manager.auth.repository.UserRepository;
import com.stalllease.manager.support.dto.SupportRequestCreateRequest;
import com.stalllease.manager.support.dto.SupportRequestResponse;
import com.stalllease.manager.support.dto.SupportRequestUpdateRequest;
import com.stalllease.manager.support.entity.SupportCategory;
import com.stalllease.manager.support.entity.SupportPriority;
import com.stalllease.manager.support.entity.SupportRequest;
import com.stalllease.manager.support.entity.SupportStatus;
import com.stalllease.manager.support.repository.SupportRequestRepository;
import com.stalllease.manager.tenant.entity.TenantProfile;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SupportRequestService {

    private final SupportRequestRepository supportRequestRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final UserRepository userRepository;

    public SupportRequestService(
            SupportRequestRepository supportRequestRepository,
            TenantProfileRepository tenantProfileRepository,
            UserRepository userRepository
    ) {
        this.supportRequestRepository = supportRequestRepository;
        this.tenantProfileRepository = tenantProfileRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<SupportRequestResponse> findMyRequests(String email) {
        TenantProfile profile = getTenantProfile(email);
        return supportRequestRepository.findByTenantProfileOrderByCreatedAtDesc(profile).stream()
                .map(SupportRequestResponse::from)
                .toList();
    }

    @Transactional
    public SupportRequestResponse create(String email, SupportRequestCreateRequest request) {
        TenantProfile profile = getTenantProfile(email);
        SupportRequest supportRequest = supportRequestRepository.save(new SupportRequest(
                profile,
                request.category(),
                request.priority(),
                request.subject().trim(),
                request.description().trim()
        ));
        return SupportRequestResponse.from(supportRequest);
    }

    @Transactional(readOnly = true)
    public List<SupportRequestResponse> findAdminRequests(
            SupportStatus status,
            SupportCategory category,
            SupportPriority priority
    ) {
        return supportRequestRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(request -> status == null || request.getStatus() == status)
                .filter(request -> category == null || request.getCategory() == category)
                .filter(request -> priority == null || request.getPriority() == priority)
                .map(SupportRequestResponse::from)
                .toList();
    }

    @Transactional
    public SupportRequestResponse update(
            Long requestId,
            String staffEmail,
            SupportRequestUpdateRequest request
    ) {
        SupportRequest supportRequest = supportRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy yêu cầu hỗ trợ"));
        AppUser staff = userRepository.findByEmailIgnoreCase(staffEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản xử lý"));

        supportRequest.setStatus(request.status());
        supportRequest.setPriority(request.priority());
        supportRequest.setStaffNote(trimToNull(request.staffNote()));
        supportRequest.setAssignedTo(staff);
        if (request.status() == SupportStatus.RESOLVED || request.status() == SupportStatus.CLOSED) {
            if (supportRequest.getResolvedAt() == null) {
                supportRequest.setResolvedAt(LocalDateTime.now());
            }
        } else {
            supportRequest.setResolvedAt(null);
        }
        return SupportRequestResponse.from(supportRequest);
    }

    private TenantProfile getTenantProfile(String email) {
        return tenantProfileRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ thuê"));
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
