package com.smartbiz.dto;

import java.time.LocalDateTime;

public record ProjectMemberDto(
    Long id,
    Long employeeId,
    String employeeCode,
    String fullName,
    String designation,
    String projectRole,
    LocalDateTime assignedAt
) {}
