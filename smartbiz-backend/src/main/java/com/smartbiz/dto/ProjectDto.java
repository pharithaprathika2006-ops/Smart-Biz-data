package com.smartbiz.dto;

import com.smartbiz.entity.enums.ProjectStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ProjectDto(
    Long id,
    String projectCode,
    String name,
    String description,
    Long customerId,
    String customerName,
    Long managerId,
    String managerName,
    LocalDate startDate,
    LocalDate endDate,
    BigDecimal budget,
    Integer completionPercentage,
    ProjectStatus status,
    long totalTasks,
    long completedTasks,
    List<ProjectMemberDto> members,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
