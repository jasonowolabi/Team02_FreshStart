package com.freshstart.dto.response;

import java.time.LocalDate;
import java.util.List;

public record ChecklistResponse(
    Long checklistId,
    String title,
    LocalDate createdDate,
    Long onboardingGuideId,
    double progressPercentage,
    List<ChecklistItemResponse> items
) {}
