package com.smartbiz.dto;

import com.smartbiz.entity.enums.Priority;
import com.smartbiz.entity.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record TaskRequest(
    @Size(max = 30)
    String taskCode,

    @NotBlank(message = "Task title is required")
    @Size(max = 180)
    String title,

    String description,

    @NotNull(message = "Project is required")
    Long projectId,

    @NotNull(message = "Assigned employee is required")
    Long assignedToId,

    TaskStatus status,
    Priority priority,

    @NotNull(message = "Due date is required")
    LocalDate dueDate
) {}
