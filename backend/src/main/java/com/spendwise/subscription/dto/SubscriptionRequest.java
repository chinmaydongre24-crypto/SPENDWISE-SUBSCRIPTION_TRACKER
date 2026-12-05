package com.spendwise.subscription.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.spendwise.common.enums.BillingCycle;
import com.spendwise.common.enums.SubscriptionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record SubscriptionRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 120) String provider,
        @Size(max = 1000) String description,
        @NotNull UUID categoryId,
        @NotNull @DecimalMin("0.0001") @Digits(integer = 15, fraction = 4) BigDecimal amount,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{3}$") String currency,
        @NotNull BillingCycle billingCycle,
        LocalDate startDate,
        LocalDate nextBillingDate,
        boolean autoRenewal,
        @Size(max = 160) String paymentMethodDescription,
        @Size(max = 500) @URL String cancellationUrl,
        @Size(max = 2000) String notes,
        @NotNull SubscriptionStatus status) {
}
