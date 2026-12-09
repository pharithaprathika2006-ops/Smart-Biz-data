package com.smartbiz.dto;

import com.smartbiz.entity.enums.ProjectStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProjectRequest(
    @Size(max = 30)
    String projectCode,

    @NotBlank(message = "Project name is required")
    @Size(max = 150)
    String name,

    String description,
    Long customerId,

    @NotNull(message = "Project manager is required")
    Long managerId,

    @NotNull(message = "Start date is required")
    LocalDate startDate,

    LocalDate endDate,

    @DecimalMin(value = "0.00", message = "Budget must be zero or positive")
    BigDecimal budget,

    @Min(0) @Max(100)
    Integer completionPercentage,

    ProjectStatus status,
    List<Long> memberEmployeeIds
) {}
