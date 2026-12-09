package com.smartbiz.dto;

import jakarta.validation.constraints.NotNull;

public record LeadAssignRequest(
    @NotNull(message = "Employee ID is required")
    Long employeeId
) {}
