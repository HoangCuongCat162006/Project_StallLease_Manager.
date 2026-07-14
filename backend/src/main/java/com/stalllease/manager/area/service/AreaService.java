package com.stalllease.manager.area.service;

import com.stalllease.manager.area.dto.AreaResponse;
import com.stalllease.manager.area.entity.Area;
import com.stalllease.manager.area.repository.AreaRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AreaService {

    private final AreaRepository areaRepository;

    public AreaService(AreaRepository areaRepository) {
        this.areaRepository = areaRepository;
    }

    @Transactional(readOnly = true)
    public List<AreaResponse> findAll() {
        return areaRepository.findAll().stream()
                .sorted(Comparator.comparing(Area::getDisplayOrder).thenComparing(Area::getCode))
                .map(this::toResponse)
                .toList();
    }

    private AreaResponse toResponse(Area area) {
        return new AreaResponse(
                area.getId(),
                area.getCode(),
                area.getName(),
                area.getDescription(),
                area.getFloorLabel(),
                area.getDisplayOrder()
        );
    }
}
