package com.stalllease.manager.publicsite.controller;

import com.stalllease.manager.area.dto.AreaResponse;
import com.stalllease.manager.area.service.AreaService;
import com.stalllease.manager.stall.dto.StallMatchRequest;
import com.stalllease.manager.stall.dto.StallRecommendationResponse;
import com.stalllease.manager.stall.dto.StallResponse;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.entity.StallType;
import com.stalllease.manager.stall.service.StallService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicCatalogController {

    private final AreaService areaService;
    private final StallService stallService;

    public PublicCatalogController(AreaService areaService, StallService stallService) {
        this.areaService = areaService;
        this.stallService = stallService;
    }

    @GetMapping("/areas")
    public List<AreaResponse> areas() {
        return areaService.findAll();
    }

    @GetMapping("/stalls")
    public List<StallResponse> stalls(
            @RequestParam(required = false) Long areaId,
            @RequestParam(required = false) StallStatus status,
            @RequestParam(required = false) StallType type,
            @RequestParam(required = false) String search
    ) {
        return stallService.findPublicStalls(areaId, status, type, search);
    }

    @GetMapping("/stalls/{id}")
    public StallResponse stall(@PathVariable Long id) {
        return stallService.findById(id);
    }

    @PostMapping("/stalls/recommendations")
    public List<StallRecommendationResponse> recommendations(@Valid @RequestBody StallMatchRequest request) {
        return stallService.recommend(request);
    }
}
