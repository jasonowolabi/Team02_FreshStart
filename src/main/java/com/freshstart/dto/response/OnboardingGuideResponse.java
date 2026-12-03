package com.freshstart.dto.response;

import com.freshstart.model.enums.OnboardingStage;
import java.time.LocalDateTime;
import java.util.List;

public record OnboardingGuideResponse(
    Long guideId,
    String title,
    String description,
    OnboardingStage stage,
    List<String> defaultTasks,
    boolean verified,
    LocalDateTime verifiedAt,
    LocalDateTime lastUpdated
) {}
