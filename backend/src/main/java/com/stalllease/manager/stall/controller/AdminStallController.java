package com.stalllease.manager.stall.controller;

import com.stalllease.manager.stall.dto.StallResponse;
import com.stalllease.manager.stall.dto.StallStatusUpdateRequest;
import com.stalllease.manager.stall.dto.StallUpsertRequest;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.entity.StallType;
import com.stalllease.manager.stall.service.StallService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/admin/stalls")
public class AdminStallController {

    private final StallService stallService;

    public AdminStallController(StallService stallService) {
        this.stallService = stallService;
    }

    @GetMapping
    public List<StallResponse> stalls(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) StallStatus status,
            @RequestParam(required = false) StallType type,
            @RequestParam(required = false) String search
    ) {
        return stallService.findAdminStalls(areaId, status, type, search);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StallResponse create(@Valid @RequestBody StallUpsertRequest request) {
        return stallService.create(request);
    }

    @PutMapping("/{id}")
    public StallResponse update(@PathVariable Long id, @Valid @RequestBody StallUpsertRequest request) {
        return stallService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        stallService.delete(id);
    }

    @PatchMapping("/{id}/status")
    public StallResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StallStatusUpdateRequest request
    ) {
        return stallService.updateStatus(id, request.status());
    }
}
