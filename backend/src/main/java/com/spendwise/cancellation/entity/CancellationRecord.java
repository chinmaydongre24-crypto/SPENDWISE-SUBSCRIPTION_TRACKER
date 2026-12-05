package com.spendwise.cancellation.entity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.spendwise.common.entity.AuditableEntity;
import com.spendwise.common.enums.CancellationStatus;
import com.spendwise.subscription.entity.Subscription;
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
        name = "cancellation_records",
        indexes = {
            @Index(name = "ix_cancellations_user_requested", columnList = "user_id, requested_at"),
            @Index(name = "ix_cancellations_subscription", columnList = "subscription_id")
        })
public class CancellationRecord extends AuditableEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_cancellations_user"))
    private User user;

    @Column(name = "subscription_id", nullable = false)
    private UUID subscriptionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                @JoinColumn(name = "subscription_id", referencedColumnName = "id", insertable = false, updatable = false),
                @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(name = "fk_cancellations_subscription_owner"))
    private Subscription subscription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private CancellationStatus status = CancellationStatus.REQUESTED;

    @Size(max = 500)
    @Column(length = 500)
    private String reason;

    @Column(name = "requested_at", nullable = false, updatable = false)
    private Instant requestedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    protected CancellationRecord() {
    }

    public CancellationRecord(User user, Subscription subscription, Instant requestedAt) {
        this.user = Objects.requireNonNull(user, "user");
        this.userId = Objects.requireNonNull(user.getId(), "user must be persisted first");
        this.subscription = Objects.requireNonNull(subscription, "subscription");
        this.subscriptionId = Objects.requireNonNull(subscription.getId(), "subscription must be persisted first");
        this.requestedAt = Objects.requireNonNull(requestedAt, "requestedAt");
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

    public CancellationStatus getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setStatus(CancellationStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
