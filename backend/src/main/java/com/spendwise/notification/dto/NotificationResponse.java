package com.spendwise.notification.dto;

import java.time.Instant;
import java.util.UUID;

import com.spendwise.common.enums.NotificationType;
import com.spendwise.notification.entity.Notification;

public record NotificationResponse(
        UUID id,
        NotificationType type,
        String title,
        String message,
        Instant createdAt,
        boolean read,
        UUID subscriptionId) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.isRead(),
                notification.getSubscriptionId());
    }
}
