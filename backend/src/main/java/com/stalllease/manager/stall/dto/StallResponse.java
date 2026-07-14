package com.stalllease.manager.stall.dto;

import java.math.BigDecimal;

public record StallResponse(
        Long id,
        Long areaId,
        String areaCode,
        String areaName,
        String code,
        String name,
        String type,
        BigDecimal sizeM2,
        BigDecimal monthlyPrice,
        BigDecimal depositAmount,
        String status,
        String description,
        String imageUrl,
        Integer gridRow,
        Integer gridCol
) {
}
