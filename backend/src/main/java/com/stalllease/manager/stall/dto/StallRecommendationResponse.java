package com.stalllease.manager.stall.dto;

import java.util.List;

public record StallRecommendationResponse(
        int matchScore,
        String fitLabel,
        List<String> reasons,
        List<String> cautions,
        StallResponse stall
) {
}
