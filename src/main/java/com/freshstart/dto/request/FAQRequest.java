package com.freshstart.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record FAQRequest(
    @NotBlank String question,
    @NotBlank String answer,
    Long categoryId,
    Set<String> tags
) {}
