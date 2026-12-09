package com.smartbiz.dto;

import com.smartbiz.entity.enums.ActivityType;
import java.time.LocalDateTime;

public record LeadActivityDto(
    Long id,
    Long leadId,
    Long customerId,
    Long performedById,
    String performedByName,
    ActivityType activityType,
    String subject,
    String description,
    LocalDateTime activityDate,
    LocalDateTime createdAt
) {}
