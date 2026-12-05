package com.spendwise.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.spendwise.common.enums.BillingCycle;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.dashboard.dto.DashboardResponse;

public record AnalyticsResponse(
        List<DashboardResponse.CurrencyMetrics> currencies,
        List<SpendingTrend> spendingTrends,
        List<CategoryComparison> categoryComparison,
        List<DashboardResponse.StatusDistribution> statusDistribution,
        List<DashboardResponse.CycleComparison> billingCycleComparison,
        List<DashboardResponse.SubscriptionSpend> mostExpensiveSubscriptions,
        LocalDate asOfDate) {

    public record SpendingTrend(String currency, String month, BigDecimal amount) {
    }

    public record CategoryComparison(
            String category,
            String currency,
            long subscriptionCount,
            BigDecimal monthlyEquivalent,
            BigDecimal yearlyProjectedExpenditure) {
    }
}
