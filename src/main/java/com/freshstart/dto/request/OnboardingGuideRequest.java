package com.freshstart.dto.request;

import com.freshstart.model.enums.OnboardingStage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OnboardingGuideRequest(
    @NotBlank String title,
    @NotBlank String description,
    @NotNull OnboardingStage stage,
    List<String> defaultTasks
) {}
