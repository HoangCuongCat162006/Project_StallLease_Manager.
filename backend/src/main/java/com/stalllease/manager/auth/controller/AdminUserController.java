package com.stalllease.manager.auth.controller;

import com.stalllease.manager.auth.dto.AdminUserCreateRequest;
import com.stalllease.manager.auth.dto.AdminUserResponse;
import com.stalllease.manager.auth.dto.AdminUserUpdateRequest;
import com.stalllease.manager.auth.entity.UserRole;
import com.stalllease.manager.auth.service.AdminUserService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<AdminUserResponse> users(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String search
    ) {
        return adminUserService.findAll(role, enabled, search);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminUserResponse create(@Valid @RequestBody AdminUserCreateRequest request) {
        return adminUserService.create(request);
    }

    @PutMapping("/{id}")
    public AdminUserResponse update(
            @PathVariable Long id,
            Principal principal,
            @Valid @RequestBody AdminUserUpdateRequest request
    ) {
        return adminUserService.update(id, principal.getName(), request);
    }
}
