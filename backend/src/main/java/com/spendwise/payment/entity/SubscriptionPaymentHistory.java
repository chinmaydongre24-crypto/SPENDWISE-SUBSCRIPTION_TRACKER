package com.spendwise.payment.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import com.spendwise.common.entity.AuditableEntity;
import com.spendwise.common.enums.PaymentStatus;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Check;

@Entity
@Table(
        name = "subscription_payment_history",
        indexes = {
            @Index(name = "ix_payments_user_paid_at", columnList = "user_id, paid_at"),
            @Index(name = "ix_payments_subscription_paid_at", columnList = "subscription_id, paid_at")
        },
        uniqueConstraints = @UniqueConstraint(
                name = "uk_payments_user_provider_reference",
                columnNames = {"user_id", "provider_reference"}))
@Check(constraints = "amount >= 0 AND char_length(currency) = 3 AND currency = upper(currency) AND (period_end IS NULL OR period_start IS NULL OR period_end >= period_start)")
public class SubscriptionPaymentHistory extends AuditableEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_payments_user"))
    private User user;

    @Column(name = "subscription_id", nullable = false)
    private UUID subscriptionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                @JoinColumn(name = "subscription_id", referencedColumnName = "id", insertable = false, updatable = false),
                @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(name = "fk_payments_subscription_owner"))
    private Subscription subscription;

    @DecimalMin(value = "0.00")
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PaymentStatus status;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "period_start")
    private LocalDate periodStart;

    @Column(name = "period_end")
    private LocalDate periodEnd;

    @Size(max = 160)
    @Column(name = "provider_reference", length = 160)
    private String providerReference;

    protected SubscriptionPaymentHistory() {
    }

    public SubscriptionPaymentHistory(User user, Subscription subscription, BigDecimal amount,
            String currency, PaymentStatus status) {
        this.user = Objects.requireNonNull(user, "user");
        this.userId = Objects.requireNonNull(user.getId(), "user must be persisted first");
        this.subscription = Objects.requireNonNull(subscription, "subscription");
        this.subscriptionId = Objects.requireNonNull(subscription.getId(), "subscription must be persisted first");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.currency = Objects.requireNonNull(currency, "currency").toUpperCase(Locale.ROOT);
        this.status = Objects.requireNonNull(status, "status");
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

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public String getProviderReference() {
        return providerReference;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = Objects.requireNonNull(amount, "amount");
    }

    public void setCurrency(String currency) {
        this.currency = Objects.requireNonNull(currency, "currency").toUpperCase(Locale.ROOT);
    }

    public void setStatus(PaymentStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    public void setPaidAt(Instant paidAt) {
        this.paidAt = paidAt;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }

    public void setProviderReference(String providerReference) {
        this.providerReference = providerReference;
    }
}
