package com.spendwise.subscription.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import com.spendwise.category.entity.Category;
import com.spendwise.common.entity.AuditableEntity;
import com.spendwise.common.enums.BillingCycle;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import org.hibernate.annotations.Check;
import org.hibernate.validator.constraints.URL;

@Entity
@Table(
        name = "subscriptions",
        indexes = {
            @Index(name = "ix_subscriptions_user_status", columnList = "user_id, status"),
            @Index(name = "ix_subscriptions_user_renewal", columnList = "user_id, next_renewal_date"),
            @Index(name = "ix_subscriptions_category", columnList = "category_id")
        },
        uniqueConstraints = @UniqueConstraint(name = "uk_subscriptions_id_user", columnNames = {"id", "user_id"}))
@Check(constraints = "amount > 0 AND char_length(currency) = 3 AND currency = upper(currency)")
public class Subscription extends AuditableEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_subscriptions_user"))
    private User user;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns(
            value = {
                @JoinColumn(name = "category_id", referencedColumnName = "id", insertable = false, updatable = false),
                @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(name = "fk_subscriptions_category_owner"))
    private Category category;

    @NotBlank
    @Size(max = 120)
    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @NotBlank
    @Size(min = 1, max = 120)
    @Column(name = "provider", nullable = false, length = 120)
    private String provider;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    @NotNull
    @DecimalMin(value = "0.0001")
    @Digits(integer = 15, fraction = 4)
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(nullable = false, length = 3)
    private String currency;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle", nullable = false, length = 16)
    private BillingCycle billingCycle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    @Column(name = "started_on")
    private LocalDate startedOn;

    @Column(name = "next_renewal_date")
    private LocalDate nextRenewalDate;

    @Column(name = "auto_renewal", nullable = false)
    private boolean autoRenewal = true;

    @Size(max = 160)
    @Column(name = "payment_method_description", length = 160)
    private String paymentMethodDescription;

    @URL
    @Size(max = 500)
    @Column(name = "cancellation_url", length = 500)
    private String cancellationUrl;

    @Size(max = 2000)
    @Column(length = 2000)
    private String notes;

    protected Subscription() {
    }

    public Subscription(User user, Category category, String name, String provider, BigDecimal amount,
            String currency, BillingCycle billingCycle) {
        this.user = Objects.requireNonNull(user, "user");
        this.userId = Objects.requireNonNull(user.getId(), "user must be persisted first");
        this.category = Objects.requireNonNull(category, "category");
        this.categoryId = Objects.requireNonNull(category.getId(), "category must be persisted first");
        this.name = Objects.requireNonNull(name, "name").trim();
        this.provider = Objects.requireNonNull(provider, "provider").trim();
        this.amount = Objects.requireNonNull(amount, "amount");
        this.currency = Objects.requireNonNull(currency, "currency").toUpperCase(Locale.ROOT);
        this.billingCycle = Objects.requireNonNull(billingCycle, "billingCycle");
    }

    public User getUser() {
        return user;
    }

    public UUID getUserId() {
        return userId;
    }

    public Category getCategory() {
        return category;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public String getProviderName() {
        return provider;
    }

    public String getPlanName() {
        return name;
    }

    public String getName() {
        return name;
    }

    public String getProvider() {
        return provider;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public LocalDate getStartedOn() {
        return startedOn;
    }

    public LocalDate getNextRenewalDate() {
        return nextRenewalDate;
    }

    public boolean isAutoRenewal() {
        return autoRenewal;
    }

    public String getPaymentMethodDescription() {
        return paymentMethodDescription;
    }

    public String getCancellationUrl() {
        return cancellationUrl;
    }

    public String getNotes() {
        return notes;
    }

    public void setCategory(Category category) {
        this.category = Objects.requireNonNull(category, "category");
        this.categoryId = Objects.requireNonNull(category.getId(), "category must be persisted first");
    }

    public void setProviderName(String providerName) {
        this.provider = Objects.requireNonNull(providerName, "providerName").trim();
    }

    public void setPlanName(String planName) {
        this.name = planName;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "name").trim();
    }

    public void setProvider(String provider) {
        this.provider = Objects.requireNonNull(provider, "provider").trim();
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = Objects.requireNonNull(amount, "amount");
    }

    public void setCurrency(String currency) {
        this.currency = Objects.requireNonNull(currency, "currency").toUpperCase(Locale.ROOT);
    }

    public void setBillingCycle(BillingCycle billingCycle) {
        this.billingCycle = Objects.requireNonNull(billingCycle, "billingCycle");
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    public void setStartedOn(LocalDate startedOn) {
        this.startedOn = startedOn;
    }

    public void setNextRenewalDate(LocalDate nextRenewalDate) {
        this.nextRenewalDate = nextRenewalDate;
    }

    public void setAutoRenewal(boolean autoRenewal) {
        this.autoRenewal = autoRenewal;
    }

    public void setPaymentMethodDescription(String paymentMethodDescription) {
        this.paymentMethodDescription = paymentMethodDescription;
    }

    public void setCancellationUrl(String cancellationUrl) {
        this.cancellationUrl = cancellationUrl;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
