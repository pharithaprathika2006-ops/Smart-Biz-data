package com.smartbiz.dto;

import java.time.LocalDateTime;

public record AuditLogDto(
    Long id,
    Long actorUserId,
    String actorEmail,
    String actionType,
    String moduleName,
    Long recordId,
    String description,
    LocalDateTime createdAt
) {}
