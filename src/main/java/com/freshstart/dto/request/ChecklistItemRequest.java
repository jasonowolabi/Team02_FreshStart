package com.freshstart.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ChecklistItemRequest(
    @NotBlank String description
) {}
