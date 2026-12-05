package com.spendwise.trial.dto;

import java.util.List;

public record TrialDashboardSummary(
        long upcomingExpirationCount,
        List<FreeTrialResponse> upcomingTrials) {
}
