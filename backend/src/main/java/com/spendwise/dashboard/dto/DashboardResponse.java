package com.spendwise.dashboard.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.spendwise.common.enums.BillingCycle;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.trial.dto.TrialDashboardSummary;

public record DashboardResponse(
        List<CurrencyMetrics> currencies,
        List<SubscriptionSpend> monthlySpending,
        List<CategorySpend> categorySpending,
        List<StatusDistribution> statusDistribution,
        List<CycleComparison> billingCycleCosts,
        List<UpcomingPayment> upcomingPayments,
        List<ActivityItem> recentActivity,
        List<SubscriptionSpend> mostExpensiveSubscriptions,
        TrialDashboardSummary freeTrialSummary,
        LocalDate asOfDate) {

    public record CurrencyMetrics(
            String currency,
            long activeSubscriptions,
            BigDecimal monthlyRecurringExpenditure,
            BigDecimal yearlyProjectedExpenditure,
            long upcomingRenewalCount,
            long cancelledSubscriptions,
            BigDecimal estimatedMonthlySavings,
            BigDecimal estimatedYearlySavings) {
    }

    public record SubscriptionSpend(
            UUID id,
            String name,
            String provider,
            String category,
            String currency,
            BillingCycle billingCycle,
            BigDecimal billedAmount,
            BigDecimal monthlyEquivalent,
            BigDecimal yearlyProjectedExpenditure,
            SubscriptionStatus status,
            LocalDate nextBillingDate) {
    }

    public record CategorySpend(
            String category,
            String currency,
            long subscriptionCount,
            BigDecimal monthlyEquivalent,
            BigDecimal yearlyProjectedExpenditure) {
    }

    public record StatusDistribution(String currency, SubscriptionStatus status, long count) {
    }

    public record CycleComparison(
            String currency,
            BillingCycle billingCycle,
            long subscriptionCount,
            BigDecimal billedAmount,
            BigDecimal monthlyEquivalent,
            BigDecimal yearlyProjectedExpenditure) {
    }

    public record UpcomingPayment(
            UUID subscriptionId,
            String name,
            String provider,
            String category,
            String currency,
            BigDecimal billedAmount,
            BillingCycle billingCycle,
            LocalDate billingDate) {
    }

    public record ActivityItem(
            String type,
            String title,
            String description,
            Instant occurredAt,
            String currency,
            BigDecimal amount,
            String status) {
    }

}
