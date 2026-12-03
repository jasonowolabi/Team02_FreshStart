package com.freshstart.dto.response;

public record CategoryResponse(
    Long categoryId,
    String categoryName,
    String description
) {}
