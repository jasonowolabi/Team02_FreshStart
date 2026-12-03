package com.freshstart.dto.response;

import com.freshstart.model.enums.GuideType;
import java.time.LocalDateTime;

public record AcademicGuideResponse(
    Long guideId,
    String title,
    String description,
    GuideType guideType,
    String content,
    boolean verified,
    LocalDateTime lastUpdated
) {}
