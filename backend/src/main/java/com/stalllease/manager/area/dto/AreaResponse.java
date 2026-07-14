package com.stalllease.manager.area.dto;

public record AreaResponse(
        Long id,
        String code,
        String name,
        String description,
        String floorLabel,
        Integer displayOrder
) {
}
