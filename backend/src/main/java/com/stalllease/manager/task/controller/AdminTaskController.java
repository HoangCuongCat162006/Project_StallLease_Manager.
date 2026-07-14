package com.stalllease.manager.task.controller;

import com.stalllease.manager.task.dto.AdminTaskResponse;
import com.stalllease.manager.task.dto.AdminTaskPriority;
import com.stalllease.manager.task.dto.AdminTaskType;
import com.stalllease.manager.task.service.AdminTaskService;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/tasks")
public class AdminTaskController {

    private final AdminTaskService adminTaskService;

    public AdminTaskController(AdminTaskService adminTaskService) {
        this.adminTaskService = adminTaskService;
    }

    @GetMapping
    public List<AdminTaskResponse> tasks(
            @RequestParam(required = false) AdminTaskType type,
            @RequestParam(required = false) AdminTaskPriority priority
    ) {
        return adminTaskService.tasks(type, priority);
    }

    @GetMapping(value = "/export.csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> exportTasks(
            @RequestParam(required = false) AdminTaskType type,
            @RequestParam(required = false) AdminTaskPriority priority
    ) {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("admin-tasks.csv")
                        .build()
                        .toString())
                .body(adminTaskService.exportTasksCsv(type, priority));
    }
}
