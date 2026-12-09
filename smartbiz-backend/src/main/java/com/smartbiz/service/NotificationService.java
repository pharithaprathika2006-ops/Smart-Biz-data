package com.smartbiz.service;

import com.smartbiz.dto.NotificationDto;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.entity.User;
import com.smartbiz.entity.enums.NotificationType;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    void createNotification(User recipient, String title, String message, NotificationType type, String referenceModule, Long referenceId);
    PagedResponse<NotificationDto> getMyNotifications(Pageable pageable);
    long getUnreadCount();
    NotificationDto markAsRead(Long id);
    int markAllAsRead();
    void deleteNotification(Long id);
    void generateTaskDeadlineAlerts();
}
