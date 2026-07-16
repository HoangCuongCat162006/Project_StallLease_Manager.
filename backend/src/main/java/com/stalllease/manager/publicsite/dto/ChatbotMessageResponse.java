package com.stalllease.manager.publicsite.dto;

import java.util.List;

public record ChatbotMessageResponse(
        String answer,
        List<String> suggestions
) {
}
