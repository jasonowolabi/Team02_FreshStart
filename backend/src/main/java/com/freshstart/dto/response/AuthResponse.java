package com.freshstart.dto.response;

import com.freshstart.model.enums.RoleType;

public record AuthResponse(
    String token,
    Long userId,
    String fullName,
    String email,
    RoleType role
) {}
