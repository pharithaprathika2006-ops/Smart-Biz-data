package com.smartbiz.dto;

import java.time.LocalDateTime;

public record DepartmentDto(
    Long id,
    String code,
    String name,
    String description,
    LocalDateTime createdAt
) {}
