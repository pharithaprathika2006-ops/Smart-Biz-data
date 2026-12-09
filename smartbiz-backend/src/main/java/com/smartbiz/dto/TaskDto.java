package com.smartbiz.dto;

import com.smartbiz.entity.enums.Priority;
import com.smartbiz.entity.enums.TaskStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskDto(
    Long id,
    String taskCode,
    String title,
    String description,
    Long projectId,
    String projectName,
    Long assignedToId,
    String assignedToName,
    Long createdById,
    TaskStatus status,
    Priority priority,
    LocalDate dueDate,
    boolean overdue,
    LocalDateTime completedAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
