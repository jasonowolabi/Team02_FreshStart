package com.freshstart.dto.response;

public record ChecklistItemResponse(
    Long itemId,
    String description,
    boolean isCompleted
) {}
