package com.smartbiz.dto;

import com.smartbiz.entity.enums.ActivityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record LeadActivityRequest(
    Long leadId,
    Long customerId,
    Long performedById,

    @NotNull(message = "Activity type is required")
    ActivityType activityType,

    @NotBlank(message = "Subject is required")
    @Size(max = 150)
    String subject,

    String description,
    LocalDateTime activityDate
) {}
