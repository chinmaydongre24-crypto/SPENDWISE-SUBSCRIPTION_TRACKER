package com.spendwise.assistant.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.spendwise.analytics.dto.AnalyticsResponse;
import com.spendwise.dashboard.dto.DashboardResponse;

public record AssistantInsightsResponse(
        boolean aiAvailable,
        String currency,
        List<String> availableCurrencies,
        LocalDate asOfDate,
        DashboardResponse.CurrencyMetrics spendingSummary,
        List<DashboardResponse.SubscriptionSpend> activeSubscriptionsByMonthlyCost,
        List<DashboardResponse.SubscriptionSpend> mostExpensiveSubscriptions,
        List<DashboardResponse.UpcomingPayment> upcomingRenewals,
        List<AnalyticsResponse.SpendingTrend> sixMonthSpendingTrend,
        Forecast forecast,
        List<Insight> insights,
        List<Recommendation> savingsRecommendations,
        List<SimilarSubscriptions> similarSubscriptions) {

    public record Forecast(
            BigDecimal averageMonthlyRecordedSpend,
            BigDecimal projectedNextMonthRecordedSpend,
            BigDecimal projectedNextSixMonthsRecordedSpend,
            String basis) {
    }

    public record Insight(String title, String detail, String kind) {
    }

    public record Recommendation(
            String title,
            String detail,
            String action,
            List<String> subscriptionNames,
            BigDecimal possibleMonthlySavings) {
    }

    public record SimilarSubscriptions(
            String title,
            String detail,
            List<String> subscriptionNames,
            String currency) {
    }
}
