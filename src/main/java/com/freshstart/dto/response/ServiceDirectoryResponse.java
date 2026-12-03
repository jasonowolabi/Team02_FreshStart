package com.freshstart.dto.response;

import java.time.LocalDateTime;

public record ServiceDirectoryResponse(
    Long serviceId,
    String serviceName,
    String description,
    String contactEmail,
    String contactPhone,
    String officeLocation,
    boolean verified,
    LocalDateTime lastUpdated
) {}
