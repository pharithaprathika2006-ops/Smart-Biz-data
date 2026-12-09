package com.smartbiz.repository;

import com.smartbiz.entity.Notification;
import com.smartbiz.entity.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByRecipientUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    long countByRecipientUserIdAndIsReadFalse(Long userId);
    boolean existsByRecipientUserIdAndTypeAndReferenceModuleAndReferenceIdAndCreatedAtAfter(
        Long recipientUserId,
        NotificationType type,
        String referenceModule,
        Long referenceId,
        LocalDateTime after
    );

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt WHERE n.recipientUser.id = :userId AND n.isRead = false")
    int markAllAsReadForUser(@Param("userId") Long userId, @Param("readAt") LocalDateTime readAt);
}
