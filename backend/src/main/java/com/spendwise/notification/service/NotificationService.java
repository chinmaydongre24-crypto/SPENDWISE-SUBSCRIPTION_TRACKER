package com.spendwise.notification.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.spendwise.common.enums.NotificationType;
import com.spendwise.notification.dto.NotificationResponse;
import com.spendwise.notification.entity.Notification;
import com.spendwise.notification.exception.NotificationNotFoundException;
import com.spendwise.notification.repository.NotificationRepository;
import com.spendwise.reminder.entity.Reminder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public boolean createFreeTrialExpirationNotification(Reminder reminder) {
        if (notificationRepository.existsByReminderId(reminder.getId())) {
            return false;
        }
        Notification notification = new Notification(
                reminder.getUser(),
                reminder.getSubscription(),
                NotificationType.FREE_TRIAL_EXPIRING,
                "Free trial ending soon");
        notification.setMessage(reminder.getMessage());
        notification.setReminder(reminder);
        notificationRepository.save(notification);
        return true;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> list(UUID userId) {
        return notificationRepository.findAllByUser_IdOrderByCreatedAtDesc(userId).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional
    public void markRead(UUID userId, UUID notificationId) {
        Notification notification = notificationRepository.findByIdAndUser_Id(notificationId, userId)
                .orElseThrow(NotificationNotFoundException::new);
        notification.setRead(true);
        notification.setReadAt(Instant.now());
    }

    @Transactional
    public void markAllRead(UUID userId) {
        Instant readAt = Instant.now();
        notificationRepository.findAllByUser_IdAndReadFalseOrderByCreatedAtDesc(userId)
                .forEach(notification -> {
                    notification.setRead(true);
                    notification.setReadAt(readAt);
                });
    }
}
