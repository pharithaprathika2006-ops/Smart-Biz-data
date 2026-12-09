package com.smartbiz.dto;

import jakarta.validation.constraints.NotNull;

public record ProjectMemberAssignRequest(
    @NotNull(message = "Employee ID is required")
    Long employeeId,
    String projectRole
) {}
