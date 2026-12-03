package com.freshstart.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record ChecklistCreateRequest(
    @NotBlank String title,
    Long onboardingGuideId,
    List<String> customItems
) {}
