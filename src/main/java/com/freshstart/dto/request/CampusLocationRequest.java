package com.freshstart.dto.request;

import com.freshstart.model.enums.BuildingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CampusLocationRequest(
    @NotBlank String locationName,
    @NotBlank String description,
    @NotNull BuildingType buildingType,
    @NotBlank String mapCoordinates
) {}
