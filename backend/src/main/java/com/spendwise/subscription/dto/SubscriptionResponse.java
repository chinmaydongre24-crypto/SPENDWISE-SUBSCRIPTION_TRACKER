package com.spendwise.subscription.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.spendwise.common.enums.BillingCycle;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.subscription.entity.Subscription;

public record SubscriptionResponse(
        UUID id,
        String name,
        String provider,
        String description,
        UUID categoryId,
        String categoryName,
        BigDecimal amount,
        String currency,
        BillingCycle billingCycle,
        LocalDate startDate,
        LocalDate nextBillingDate,
        boolean autoRenewal,
        String paymentMethodDescription,
        String cancellationUrl,
        String notes,
        SubscriptionStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public static SubscriptionResponse from(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getName(),
                subscription.getProvider(),
                subscription.getDescription(),
                subscription.getCategoryId(),
                subscription.getCategory().getName(),
                subscription.getAmount(),
                subscription.getCurrency(),
                subscription.getBillingCycle(),
                subscription.getStartedOn(),
                subscription.getNextRenewalDate(),
                subscription.isAutoRenewal(),
                subscription.getPaymentMethodDescription(),
                subscription.getCancellationUrl(),
                subscription.getNotes(),
                subscription.getStatus(),
                subscription.getCreatedAt(),
                subscription.getUpdatedAt());
    }
}
