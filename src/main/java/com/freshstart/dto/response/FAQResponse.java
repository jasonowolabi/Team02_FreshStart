package com.freshstart.dto.response;

import java.time.LocalDateTime;
import java.util.Set;

public record FAQResponse(
    Long faqId,
    String question,
    String answer,
    Long categoryId,
    String categoryName,
    Set<String> tags,
    boolean verified,
    LocalDateTime dateUpdated
) {}
