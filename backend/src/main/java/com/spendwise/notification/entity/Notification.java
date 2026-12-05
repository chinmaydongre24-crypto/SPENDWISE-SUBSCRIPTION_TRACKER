package com.spendwise.notification.entity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.spendwise.common.entity.AuditableEntity;
import com.spendwise.common.enums.NotificationType;
import com.spendwise.subscription.entity.Subscription;
import com.spendwise.reminder.entity.Reminder;
import com.spendwise.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Size;

@Entity
@Table(
        name = "notifications",
        indexes = {
            @Index(name = "ix_notifications_user_read_created", columnList = "user_id, is_read, created_at"),
            @Index(name = "ix_notifications_subscription", columnList = "subscription_id")
        },
        uniqueConstraints = @UniqueConstraint(name = "uk_notifications_reminder", columnNames = "reminder_id"))
public class Notification extends AuditableEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_notifications_user"))
    private User user;

    @Column(name = "subscription_id")
    private UUID subscriptionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns(
            value = {
                @JoinColumn(name = "subscription_id", referencedColumnName = "id", insertable = false, updatable = false),
                @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(name = "fk_notifications_subscription_owner"))
    private Subscription subscription;

    @Column(name = "reminder_id")
    private UUID reminderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns(
            value = {
                @JoinColumn(name = "reminder_id", referencedColumnName = "id", insertable = false, updatable = false),
                @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(name = "fk_notifications_reminder_owner"))
    private Reminder reminder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private NotificationType type;

    @Size(min = 1, max = 160)
    @Column(nullable = false, length = 160)
    private String title;

    @Size(max = 1000)
    @Column(length = 1000)
    private String message;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "read_at")
    private Instant readAt;

    protected Notification() {
    }

    public Notification(User user, Subscription subscription, NotificationType type, String title) {
        this.user = Objects.requireNonNull(user, "user");
        this.userId = Objects.requireNonNull(user.getId(), "user must be persisted first");
        this.subscription = subscription;
        this.subscriptionId = subscription == null
                ? null
                : Objects.requireNonNull(subscription.getId(), "subscription must be persisted first");
        this.type = Objects.requireNonNull(type, "type");
        this.title = Objects.requireNonNull(title, "title").trim();
    }

    public User getUser() {
        return user;
    }

    public UUID getUserId() {
        return userId;
    }

    public Subscription getSubscription() {
        return subscription;
    }

    public UUID getSubscriptionId() {
        return subscriptionId;
    }

    public UUID getReminderId() {
        return reminderId;
    }

    public NotificationType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void setType(NotificationType type) {
        this.type = Objects.requireNonNull(type, "type");
    }

    public void setTitle(String title) {
        this.title = Objects.requireNonNull(title, "title").trim();
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }

    public void setReminder(Reminder reminder) {
        this.reminder = Objects.requireNonNull(reminder, "reminder");
        this.reminderId = Objects.requireNonNull(reminder.getId(), "reminder must be persisted first");
    }
}
