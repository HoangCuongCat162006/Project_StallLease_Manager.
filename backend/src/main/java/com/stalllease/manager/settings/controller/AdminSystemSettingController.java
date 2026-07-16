package com.stalllease.manager.settings.controller;

import com.stalllease.manager.settings.dto.SystemSettingResponse;
import com.stalllease.manager.settings.dto.SystemSettingUpdateRequest;
import com.stalllease.manager.settings.service.SystemSettingService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/settings")
public class AdminSystemSettingController {

    private final SystemSettingService settingService;

    public AdminSystemSettingController(SystemSettingService settingService) {
        this.settingService = settingService;
    }

    @GetMapping
    public List<SystemSettingResponse> settings() {
        return settingService.findAll();
    }

    @PutMapping("/{key}")
    public SystemSettingResponse update(
            @PathVariable String key,
            @Valid @RequestBody SystemSettingUpdateRequest request
    ) {
        return settingService.update(key, request);
    }
}
