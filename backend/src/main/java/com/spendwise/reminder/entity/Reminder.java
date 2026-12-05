package com.spendwise.reminder.entity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.spendwise.common.entity.AuditableEntity;
import com.spendwise.common.enums.ReminderChannel;
import com.spendwise.common.enums.ReminderStatus;
import com.spendwise.subscription.entity.Subscription;
import com.spendwise.trial.entity.FreeTrial;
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
import jakarta.validation.constraints.Size;

@Entity
@Table(
        name = "reminders",
        indexes = {
            @Index(name = "ix_reminders_user_status_due", columnList = "user_id, status, due_at"),
            @Index(name = "ix_reminders_subscription", columnList = "subscription_id"),
            @Index(name = "ix_reminders_trial_due", columnList = "free_trial_id, due_at")
        },
        uniqueConstraints = {
            @jakarta.persistence.UniqueConstraint(
                    name = "uk_reminders_trial_due", columnNames = {"free_trial_id", "due_at"}),
            @jakarta.persistence.UniqueConstraint(
                    name = "uk_reminders_id_user", columnNames = {"id", "user_id"})
        })
public class Reminder extends AuditableEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_reminders_user"))
    private User user;

    @Column(name = "subscription_id", nullable = false)
    private UUID subscriptionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                @JoinColumn(name = "subscription_id", referencedColumnName = "id", insertable = false, updatable = false),
                @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(name = "fk_reminders_subscription_owner"))
    private Subscription subscription;

    @Column(name = "free_trial_id")
    private UUID freeTrialId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns(
            value = {
                @JoinColumn(name = "free_trial_id", referencedColumnName = "id", insertable = false, updatable = false),
                @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(name = "fk_reminders_trial_owner"))
    private FreeTrial freeTrial;

    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ReminderChannel channel = ReminderChannel.IN_APP;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ReminderStatus status = ReminderStatus.PENDING;

    @Size(max = 500)
    @Column(length = 500)
    private String message;

    @Column(name = "sent_at")
    private Instant sentAt;

    protected Reminder() {
    }

    public Reminder(User user, Subscription subscription, Instant dueAt) {
        this.user = Objects.requireNonNull(user, "user");
        this.userId = Objects.requireNonNull(user.getId(), "user must be persisted first");
        this.subscription = Objects.requireNonNull(subscription, "subscription");
        this.subscriptionId = Objects.requireNonNull(subscription.getId(), "subscription must be persisted first");
        this.dueAt = Objects.requireNonNull(dueAt, "dueAt");
    }

    public Reminder(User user, Subscription subscription, FreeTrial freeTrial, Instant dueAt) {
        this(user, subscription, dueAt);
        this.freeTrial = Objects.requireNonNull(freeTrial, "freeTrial");
        this.freeTrialId = Objects.requireNonNull(freeTrial.getId(), "freeTrial must be persisted first");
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

    public UUID getFreeTrialId() {
        return freeTrialId;
    }

    public FreeTrial getFreeTrial() {
        return freeTrial;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public ReminderChannel getChannel() {
        return channel;
    }

    public ReminderStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = Objects.requireNonNull(dueAt, "dueAt");
    }

    public void setChannel(ReminderChannel channel) {
        this.channel = Objects.requireNonNull(channel, "channel");
    }

    public void setStatus(ReminderStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setSentAt(Instant sentAt) {
        this.sentAt = sentAt;
    }
}
