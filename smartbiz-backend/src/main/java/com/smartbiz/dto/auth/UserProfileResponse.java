package com.smartbiz.dto.auth;

import com.smartbiz.entity.enums.Role;
import java.time.LocalDateTime;

public record UserProfileResponse(
    Long id,
    String fullName,
    String email,
    Role role,
    Boolean isActive,
    Long employeeId,
    String employeeCode,
    LocalDateTime lastLoginAt,
    LocalDateTime createdAt
) {}
