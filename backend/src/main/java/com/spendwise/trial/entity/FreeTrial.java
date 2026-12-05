package com.spendwise.trial.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.spendwise.common.entity.AuditableEntity;
import com.spendwise.common.enums.FreeTrialStatus;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import org.hibernate.annotations.Check;

@Entity
@Table(
        name = "free_trials",
        indexes = @Index(name = "ix_free_trials_user_status", columnList = "user_id, status"),
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_free_trials_subscription", columnNames = "subscription_id"),
            @UniqueConstraint(name = "uk_free_trials_id_user", columnNames = {"id", "user_id"})
        })
@Check(constraints = "ends_at > starts_at")
public class FreeTrial extends AuditableEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_free_trials_user"))
    private User user;

    @Column(name = "subscription_id", nullable = false)
    private UUID subscriptionId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                @JoinColumn(name = "subscription_id", referencedColumnName = "id", insertable = false, updatable = false),
                @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(name = "fk_free_trials_subscription_owner"))
    private Subscription subscription;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Column(name = "converted_at")
    private Instant convertedAt;

    @Column(name = "payment_details_provided", nullable = false)
    private boolean paymentDetailsProvided;

    @DecimalMin(value = "0.0001")
    @Digits(integer = 15, fraction = 4)
    @Column(name = "expected_post_trial_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal expectedPostTrialPrice;

    @Column(name = "auto_renewal", nullable = false)
    private boolean autoRenewal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private FreeTrialStatus status = FreeTrialStatus.ACTIVE_TRIAL;

    protected FreeTrial() {
    }

    public FreeTrial(
            User user,
            Subscription subscription,
            Instant startsAt,
            Instant endsAt,
            boolean paymentDetailsProvided,
            BigDecimal expectedPostTrialPrice,
            boolean autoRenewal) {
        this.user = Objects.requireNonNull(user, "user");
        this.userId = Objects.requireNonNull(user.getId(), "user must be persisted first");
        this.subscription = Objects.requireNonNull(subscription, "subscription");
        this.subscriptionId = Objects.requireNonNull(subscription.getId(), "subscription must be persisted first");
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt");
        this.endsAt = Objects.requireNonNull(endsAt, "endsAt");
        this.paymentDetailsProvided = paymentDetailsProvided;
        this.expectedPostTrialPrice = Objects.requireNonNull(expectedPostTrialPrice, "expectedPostTrialPrice");
        this.autoRenewal = autoRenewal;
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

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public Instant getConvertedAt() {
        return convertedAt;
    }

    public FreeTrialStatus getStatus() {
        return status;
    }

    public boolean isPaymentDetailsProvided() {
        return paymentDetailsProvided;
    }

    public BigDecimal getExpectedPostTrialPrice() {
        return expectedPostTrialPrice;
    }

    public boolean isAutoRenewal() {
        return autoRenewal;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt");
    }

    public void setEndsAt(Instant endsAt) {
        this.endsAt = Objects.requireNonNull(endsAt, "endsAt");
    }

    public void setConvertedAt(Instant convertedAt) {
        this.convertedAt = convertedAt;
    }

    public void setStatus(FreeTrialStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    public void setPaymentDetailsProvided(boolean paymentDetailsProvided) {
        this.paymentDetailsProvided = paymentDetailsProvided;
    }

    public void setExpectedPostTrialPrice(BigDecimal expectedPostTrialPrice) {
        this.expectedPostTrialPrice = Objects.requireNonNull(expectedPostTrialPrice, "expectedPostTrialPrice");
    }

    public void setAutoRenewal(boolean autoRenewal) {
        this.autoRenewal = autoRenewal;
    }
}
