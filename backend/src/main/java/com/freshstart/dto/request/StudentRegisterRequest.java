package com.freshstart.dto.request;

import jakarta.validation.constraints.*;

public record StudentRegisterRequest(
    @NotBlank(message = "Full name is required")
    String fullName,

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email format is required")
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    String password,

    @NotBlank(message = "Matric number is required")
    String matricNumber,

    @NotBlank(message = "Department is required")
    String department,

    @NotNull(message = "Level is required")
    @Min(100) @Max(600)
    Integer level
) {}
