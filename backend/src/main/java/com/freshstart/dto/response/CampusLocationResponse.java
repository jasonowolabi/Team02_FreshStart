package com.freshstart.dto.response;

import com.freshstart.model.enums.BuildingType;
import java.time.LocalDateTime;

public record CampusLocationResponse(
    Long locationId,
    String locationName,
    String description,
    BuildingType buildingType,
    String mapCoordinates,
    boolean verified,
    LocalDateTime lastUpdated
) {}
