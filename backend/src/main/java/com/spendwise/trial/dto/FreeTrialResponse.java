package com.spendwise.trial.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.spendwise.common.enums.FreeTrialStatus;

public record FreeTrialResponse(
        UUID id,
        UUID subscriptionId,
        String subscriptionName,
        String provider,
        String currency,
        LocalDate startDate,
        LocalDate endDate,
        boolean paymentDetailsProvided,
        BigDecimal expectedPostTrialPrice,
        boolean autoRenewal,
        FreeTrialStatus status,
        long remainingDays) {
}
