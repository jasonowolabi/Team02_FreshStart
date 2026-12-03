package com.freshstart.dto.request;

import com.freshstart.model.enums.GuideType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AcademicGuideRequest(
    @NotBlank String title,
    @NotBlank String description,
    @NotNull GuideType guideType,
    @NotBlank String content
) {}
