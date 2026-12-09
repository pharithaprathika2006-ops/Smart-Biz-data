package com.smartbiz.dto;

import com.smartbiz.entity.enums.NotificationType;
import java.time.LocalDateTime;

public record NotificationDto(
    Long id,
    Long recipientUserId,
    String title,
    String message,
    NotificationType type,
    String referenceModule,
    Long referenceId,
    Boolean isRead,
    LocalDateTime readAt,
    LocalDateTime createdAt
) {}
