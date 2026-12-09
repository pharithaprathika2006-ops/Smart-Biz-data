package com.smartbiz.service.impl;

import com.smartbiz.dto.NotificationDto;
import com.smartbiz.dto.PagedResponse;
import com.smartbiz.entity.Notification;
import com.smartbiz.entity.Task;
import com.smartbiz.entity.User;
import com.smartbiz.entity.enums.NotificationType;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.exception.UnauthorizedException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.NotificationRepository;
import com.smartbiz.repository.TaskRepository;
import com.smartbiz.service.NotificationService;
import com.smartbiz.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final TaskRepository taskRepository;
    private final EntityMapper mapper;

    public NotificationServiceImpl(
        NotificationRepository notificationRepository,
        TaskRepository taskRepository,
        EntityMapper mapper
    ) {
        this.notificationRepository = notificationRepository;
        this.taskRepository = taskRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void createNotification(
        User recipient,
        String title,
        String message,
        NotificationType type,
        String referenceModule,
        Long referenceId
    ) {
        if (recipient == null) {
            return;
        }
        Notification notification = new Notification();
        notification.setRecipientUser(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceModule(referenceModule);
        notification.setReferenceId(referenceId);
        notification.setIsRead(false);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationDto> getMyNotifications(Pageable pageable) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        Page<NotificationDto> page = notificationRepository
            .findByRecipientUserIdOrderByCreatedAtDesc(userId, pageable)
            .map(mapper::toNotificationDto);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUser().getId();
        return notificationRepository.countByRecipientUserIdAndIsReadFalse(userId);
    }

    @Override
    @Transactional
    public NotificationDto markAsRead(Long id) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        Notification notification = notificationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!notification.getRecipientUser().getId().equals(userId)) {
            throw new UnauthorizedException("Cannot modify another user's notification.");
        }
        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
            notification = notificationRepository.save(notification);
        }
        return mapper.toNotificationDto(notification);
    }

    @Override
    @Transactional
    public int markAllAsRead() {
        Long userId = SecurityUtils.getCurrentUser().getId();
        return notificationRepository.markAllAsReadForUser(userId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void deleteNotification(Long id) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        Notification notification = notificationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!notification.getRecipientUser().getId().equals(userId)) {
            throw new UnauthorizedException("Cannot delete another user's notification.");
        }
        notificationRepository.delete(notification);
    }

    @Override
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void generateTaskDeadlineAlerts() {
        LocalDate today = LocalDate.now();
        LocalDate approachingCutoff = today.plusDays(2);
        LocalDateTime dedupeWindow = LocalDateTime.now().minusHours(24);

        List<Task> tasks = taskRepository.findUpcomingOrOverdueTasks(approachingCutoff);
        for (Task task : tasks) {
            User recipient = task.getAssignedTo().getUser();
            if (recipient == null) {
                continue;
            }
            boolean overdue = task.getDueDate().isBefore(today);
            NotificationType type = overdue ? NotificationType.TASK_OVERDUE : NotificationType.DEADLINE_APPROACHING;
            boolean alreadySent = notificationRepository
                .existsByRecipientUserIdAndTypeAndReferenceModuleAndReferenceIdAndCreatedAtAfter(
                    recipient.getId(), type, "TASK", task.getId(), dedupeWindow
                );
            if (!alreadySent) {
                String title = overdue
                    ? "Task Overdue: " + task.getTitle()
                    : "Deadline Approaching: " + task.getTitle();
                String message = overdue
                    ? "Task " + task.getTaskCode() + " was due on " + task.getDueDate() + "."
                    : "Task " + task.getTaskCode() + " is due on " + task.getDueDate() + ".";
                createNotification(recipient, title, message, type, "TASK", task.getId());
            }
        }
    }
}
