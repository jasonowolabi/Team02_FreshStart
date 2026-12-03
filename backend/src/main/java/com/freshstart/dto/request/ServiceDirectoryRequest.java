package com.freshstart.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ServiceDirectoryRequest(
    @NotBlank String serviceName,
    @NotBlank String description,
    @Email String contactEmail,
    String contactPhone,
    String officeLocation
) {}
