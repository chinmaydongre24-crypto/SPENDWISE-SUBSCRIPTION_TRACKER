package com.spendwise.trial.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record FreeTrialRequest(
        @NotNull UUID subscriptionId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        boolean paymentDetailsProvided,
        @NotNull @DecimalMin(value = "0.0001") @Digits(integer = 15, fraction = 4)
                BigDecimal expectedPostTrialPrice,
        boolean autoRenewal) {
}
