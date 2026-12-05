package com.spendwise.dashboard.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Stream;

import com.spendwise.analytics.dto.AnalyticsResponse;
import com.spendwise.analytics.dto.AnalyticsResponse.SpendingTrend;
import com.spendwise.cancellation.entity.CancellationRecord;
import com.spendwise.cancellation.repository.CancellationRecordRepository;
import com.spendwise.common.enums.BillingCycle;
import com.spendwise.common.enums.PaymentStatus;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.dashboard.dto.DashboardResponse;
import com.spendwise.dashboard.dto.DashboardResponse.ActivityItem;
import com.spendwise.dashboard.dto.DashboardResponse.CategorySpend;
import com.spendwise.dashboard.dto.DashboardResponse.CurrencyMetrics;
import com.spendwise.dashboard.dto.DashboardResponse.CycleComparison;
import com.spendwise.dashboard.dto.DashboardResponse.StatusDistribution;
import com.spendwise.dashboard.dto.DashboardResponse.SubscriptionSpend;
import com.spendwise.dashboard.dto.DashboardResponse.UpcomingPayment;
import com.spendwise.dashboard.repository.MonthlyPaymentTotal;
import com.spendwise.payment.entity.SubscriptionPaymentHistory;
import com.spendwise.payment.repository.SubscriptionPaymentHistoryRepository;
import com.spendwise.subscription.entity.Subscription;
import com.spendwise.subscription.repository.SubscriptionRepository;
import com.spendwise.trial.dto.TrialDashboardSummary;
import com.spendwise.trial.service.FreeTrialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private static final BigDecimal TWELVE = new BigDecimal("12");
    private static final BigDecimal FIFTY_TWO = new BigDecimal("52");
    private static final int MONEY_SCALE = 4;
    private static final int UPCOMING_DAYS = 30;
    private static final int UPCOMING_LIMIT = 8;
    private static final int TREND_MONTHS = 6;

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionPaymentHistoryRepository paymentHistoryRepository;
    private final CancellationRecordRepository cancellationRecordRepository;
    private final FreeTrialService freeTrialService;

    public DashboardService(
            SubscriptionRepository subscriptionRepository,
            SubscriptionPaymentHistoryRepository paymentHistoryRepository,
            CancellationRecordRepository cancellationRecordRepository,
            FreeTrialService freeTrialService) {
        this.subscriptionRepository = subscriptionRepository;
        this.paymentHistoryRepository = paymentHistoryRepository;
        this.cancellationRecordRepository = cancellationRecordRepository;
        this.freeTrialService = freeTrialService;
    }

    @Transactional
    public DashboardResponse getDashboard(UUID userId) {
        Snapshot snapshot = createSnapshot(userId, false, true);
        TrialDashboardSummary freeTrialSummary = freeTrialService.dashboardSummary(userId);
        return new DashboardResponse(
                snapshot.currencyMetrics(),
                snapshot.monthlySpending(),
                snapshot.categorySpending(),
                snapshot.statusDistribution(),
                snapshot.billingCycleCosts(),
                snapshot.upcomingPayments(),
                snapshot.recentActivity(),
                snapshot.mostExpensiveSubscriptions(),
                freeTrialSummary,
                snapshot.asOfDate());
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(UUID userId) {
        Snapshot snapshot = createSnapshot(userId, true, false);
        List<AnalyticsResponse.CategoryComparison> categoryComparison = snapshot.categorySpending().stream()
                .map(category -> new AnalyticsResponse.CategoryComparison(
                        category.category(),
                        category.currency(),
                        category.subscriptionCount(),
                        category.monthlyEquivalent(),
                        category.yearlyProjectedExpenditure()))
                .toList();
        return new AnalyticsResponse(
                snapshot.currencyMetrics(),
                snapshot.spendingTrends(),
                categoryComparison,
                snapshot.statusDistribution(),
                snapshot.billingCycleCosts(),
                snapshot.mostExpensiveSubscriptions(),
                snapshot.asOfDate());
    }

    private Snapshot createSnapshot(UUID userId, boolean includeTrend, boolean includeActivity) {
        LocalDate asOfDate = LocalDate.now(ZoneOffset.UTC);
        List<Subscription> subscriptions = subscriptionRepository.findAllByUser_Id(userId);
        Map<String, CurrencyTotals> currencies = new TreeMap<>();
        Map<CategoryCurrency, CategoryTotals> categories = new TreeMap<>(
                Comparator.comparing(CategoryCurrency::currency).thenComparing(CategoryCurrency::category));
        Map<CurrencyCycle, CycleTotals> cycles = new TreeMap<>(
                Comparator.comparing(CurrencyCycle::currency)
                        .thenComparing(value -> value.billingCycle().ordinal()));
        Map<CurrencyStatus, Long> statuses = new TreeMap<>(
                Comparator.comparing(CurrencyStatus::currency)
                        .thenComparing(value -> value.status().ordinal()));
        List<SubscriptionSpend> monthlySpending = new ArrayList<>();
        List<Subscription> upcoming = new ArrayList<>();
        Map<String, SubscriptionSpend> mostExpensive = new LinkedHashMap<>();
        LocalDate upcomingThrough = asOfDate.plusDays(UPCOMING_DAYS);

        for (Subscription subscription : subscriptions) {
            String currency = subscription.getCurrency();
            CurrencyTotals totals = currencies.computeIfAbsent(currency, ignored -> new CurrencyTotals());
            statuses.merge(new CurrencyStatus(currency, subscription.getStatus()), 1L, Long::sum);
            BigDecimal billedAmount = subscription.getAmount();
            BigDecimal monthlyEquivalent = monthlyEquivalent(billedAmount, subscription.getBillingCycle());

            if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
                totals.cancelledSubscriptions++;
                totals.estimatedMonthlySavings = totals.estimatedMonthlySavings.add(monthlyEquivalent);
            }

            if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
                continue;
            }

            totals.activeSubscriptions++;
            totals.monthlyRecurringExpenditure = totals.monthlyRecurringExpenditure.add(monthlyEquivalent);
            SubscriptionSpend spend = toSpend(subscription, monthlyEquivalent);
            monthlySpending.add(spend);

            CategoryCurrency categoryKey = new CategoryCurrency(currency, subscription.getCategory().getName());
            CategoryTotals categoryTotals = categories.computeIfAbsent(categoryKey, ignored -> new CategoryTotals());
            categoryTotals.subscriptionCount++;
            categoryTotals.monthlyEquivalent = categoryTotals.monthlyEquivalent.add(monthlyEquivalent);
            categoryTotals.yearlyProjectedExpenditure =
                    categoryTotals.yearlyProjectedExpenditure.add(monthlyEquivalent.multiply(TWELVE));

            CurrencyCycle cycleKey = new CurrencyCycle(currency, subscription.getBillingCycle());
            CycleTotals cycleTotals = cycles.computeIfAbsent(cycleKey, ignored -> new CycleTotals());
            cycleTotals.subscriptionCount++;
            cycleTotals.billedAmount = cycleTotals.billedAmount.add(billedAmount);
            cycleTotals.monthlyEquivalent = cycleTotals.monthlyEquivalent.add(monthlyEquivalent);
            cycleTotals.yearlyProjectedExpenditure =
                    cycleTotals.yearlyProjectedExpenditure.add(monthlyEquivalent.multiply(TWELVE));

            SubscriptionSpend priorMostExpensive = mostExpensive.get(currency);
            if (priorMostExpensive == null
                    || monthlyEquivalent.compareTo(priorMostExpensive.monthlyEquivalent()) > 0) {
                mostExpensive.put(currency, spend);
            }

            LocalDate renewalDate = subscription.getNextRenewalDate();
            if (renewalDate != null && !renewalDate.isBefore(asOfDate) && !renewalDate.isAfter(upcomingThrough)) {
                totals.upcomingRenewalCount++;
                upcoming.add(subscription);
            }
        }

        List<CurrencyMetrics> currencyMetrics = currencies.entrySet().stream()
                .map(entry -> {
                    CurrencyTotals totals = entry.getValue();
                    BigDecimal yearlyProjection = totals.monthlyRecurringExpenditure.multiply(TWELVE);
                    return new CurrencyMetrics(
                            entry.getKey(),
                            totals.activeSubscriptions,
                            money(totals.monthlyRecurringExpenditure),
                            money(yearlyProjection),
                            totals.upcomingRenewalCount,
                            totals.cancelledSubscriptions,
                            money(totals.estimatedMonthlySavings),
                            money(totals.estimatedMonthlySavings.multiply(TWELVE)));
                })
                .toList();

        List<CategorySpend> categorySpending = categories.entrySet().stream()
                .map(entry -> new CategorySpend(
                        entry.getKey().category(),
                        entry.getKey().currency(),
                        entry.getValue().subscriptionCount,
                        money(entry.getValue().monthlyEquivalent),
                        money(entry.getValue().yearlyProjectedExpenditure)))
                .toList();

        List<CycleComparison> billingCycleCosts = cycles.entrySet().stream()
                .map(entry -> new CycleComparison(
                        entry.getKey().currency(),
                        entry.getKey().billingCycle(),
                        entry.getValue().subscriptionCount,
                        money(entry.getValue().billedAmount),
                        money(entry.getValue().monthlyEquivalent),
                        money(entry.getValue().yearlyProjectedExpenditure)))
                .toList();

        List<StatusDistribution> statusDistribution = statuses.entrySet().stream()
                .map(entry -> new StatusDistribution(
                        entry.getKey().currency(), entry.getKey().status(), entry.getValue()))
                .toList();

        List<UpcomingPayment> upcomingPayments = upcoming.stream()
                .sorted(Comparator.comparing(Subscription::getNextRenewalDate))
                .limit(UPCOMING_LIMIT)
                .map(subscription -> new UpcomingPayment(
                        subscription.getId(),
                        subscription.getName(),
                        subscription.getProvider(),
                        subscription.getCategory().getName(),
                        subscription.getCurrency(),
                        subscription.getAmount(),
                        subscription.getBillingCycle(),
                        subscription.getNextRenewalDate()))
                .toList();

        return new Snapshot(
                currencyMetrics,
                monthlySpending.stream()
                        .sorted(Comparator.comparing(SubscriptionSpend::monthlyEquivalent).reversed())
                        .toList(),
                categorySpending,
                statusDistribution,
                billingCycleCosts,
                upcomingPayments,
                includeActivity ? recentActivity(userId) : List.of(),
                mostExpensive.values().stream()
                        .sorted(Comparator.comparing(SubscriptionSpend::currency))
                        .toList(),
                includeTrend ? spendingTrends(userId, currencies.keySet(), asOfDate) : List.of(),
                asOfDate);
    }

    private List<SpendingTrend> spendingTrends(UUID userId, Iterable<String> subscriptionCurrencies, LocalDate asOfDate) {
        YearMonth firstMonth = YearMonth.from(asOfDate).minusMonths(TREND_MONTHS - 1L);
        Instant since = firstMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        List<MonthlyPaymentTotal> totals = paymentHistoryRepository.sumMonthlyPaymentsByCurrency(
                userId, PaymentStatus.SUCCEEDED, since);
        Map<CurrencyMonth, BigDecimal> amounts = new TreeMap<>(
                Comparator.comparing(CurrencyMonth::currency).thenComparing(CurrencyMonth::month));
        for (MonthlyPaymentTotal total : totals) {
            YearMonth month = YearMonth.of(total.getPaymentYear(), total.getPaymentMonth());
            if (!month.isBefore(firstMonth) && !month.isAfter(YearMonth.from(asOfDate))) {
                amounts.put(new CurrencyMonth(total.getCurrency(), month), total.getAmount());
            }
        }

        java.util.Set<String> currencies = new java.util.TreeSet<>();
        subscriptionCurrencies.forEach(currencies::add);
        amounts.keySet().forEach(key -> currencies.add(key.currency()));
        List<SpendingTrend> trends = new ArrayList<>();
        for (String currency : currencies) {
            for (int offset = 0; offset < TREND_MONTHS; offset++) {
                YearMonth month = firstMonth.plusMonths(offset);
                trends.add(new SpendingTrend(
                        currency,
                        month.toString(),
                        money(amounts.getOrDefault(new CurrencyMonth(currency, month), BigDecimal.ZERO))));
            }
        }
        return List.copyOf(trends);
    }

    private List<ActivityItem> recentActivity(UUID userId) {
        List<ActivityItem> payments = paymentHistoryRepository
                .findTop10ByUser_IdAndPaidAtIsNotNullOrderByPaidAtDesc(userId).stream()
                .map(this::paymentActivity)
                .toList();
        List<ActivityItem> cancellations = cancellationRecordRepository
                .findTop10ByUser_IdOrderByRequestedAtDesc(userId).stream()
                .map(this::cancellationActivity)
                .toList();
        return Stream.concat(payments.stream(), cancellations.stream())
                .sorted(Comparator.comparing(ActivityItem::occurredAt).reversed())
                .limit(8)
                .toList();
    }

    private ActivityItem paymentActivity(SubscriptionPaymentHistory payment) {
        String status = payment.getStatus().name();
        String title = switch (payment.getStatus()) {
            case SUCCEEDED -> "Payment recorded";
            case FAILED -> "Payment failed";
            case REFUNDED -> "Payment refunded";
            case PENDING -> "Payment pending";
        };
        return new ActivityItem(
                "PAYMENT",
                title,
                payment.getSubscription().getName(),
                payment.getPaidAt(),
                payment.getCurrency(),
                payment.getAmount(),
                status);
    }

    private ActivityItem cancellationActivity(CancellationRecord cancellation) {
        return new ActivityItem(
                "CANCELLATION",
                "Cancellation " + cancellation.getStatus().name().toLowerCase().replace('_', ' '),
                cancellation.getSubscription().getName(),
                cancellation.getRequestedAt(),
                cancellation.getSubscription().getCurrency(),
                null,
                cancellation.getStatus().name());
    }

    private SubscriptionSpend toSpend(Subscription subscription, BigDecimal monthlyEquivalent) {
        return new SubscriptionSpend(
                subscription.getId(),
                subscription.getName(),
                subscription.getProvider(),
                subscription.getCategory().getName(),
                subscription.getCurrency(),
                subscription.getBillingCycle(),
                subscription.getAmount(),
                money(monthlyEquivalent),
                money(monthlyEquivalent.multiply(TWELVE)),
                subscription.getStatus(),
                subscription.getNextRenewalDate());
    }

    private BigDecimal monthlyEquivalent(BigDecimal amount, BillingCycle billingCycle) {
        return switch (billingCycle) {
            case WEEKLY -> amount.multiply(FIFTY_TWO).divide(TWELVE, 12, RoundingMode.HALF_UP);
            case MONTHLY -> amount;
            case QUARTERLY -> amount.divide(new BigDecimal("3"), 12, RoundingMode.HALF_UP);
            case YEARLY -> amount.divide(TWELVE, 12, RoundingMode.HALF_UP);
        };
    }

    private BigDecimal money(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private record Snapshot(
            List<CurrencyMetrics> currencyMetrics,
            List<SubscriptionSpend> monthlySpending,
            List<CategorySpend> categorySpending,
            List<StatusDistribution> statusDistribution,
            List<CycleComparison> billingCycleCosts,
            List<UpcomingPayment> upcomingPayments,
            List<ActivityItem> recentActivity,
            List<SubscriptionSpend> mostExpensiveSubscriptions,
            List<SpendingTrend> spendingTrends,
            LocalDate asOfDate) {
    }

    private record CategoryCurrency(String currency, String category) {
    }

    private record CurrencyCycle(String currency, BillingCycle billingCycle) {
    }

    private record CurrencyStatus(String currency, SubscriptionStatus status) {
    }

    private record CurrencyMonth(String currency, YearMonth month) {
    }

    private static final class CurrencyTotals {
        private long activeSubscriptions;
        private BigDecimal monthlyRecurringExpenditure = BigDecimal.ZERO;
        private long upcomingRenewalCount;
        private long cancelledSubscriptions;
        private BigDecimal estimatedMonthlySavings = BigDecimal.ZERO;
    }

    private static final class CategoryTotals {
        private long subscriptionCount;
        private BigDecimal monthlyEquivalent = BigDecimal.ZERO;
        private BigDecimal yearlyProjectedExpenditure = BigDecimal.ZERO;
    }

    private static final class CycleTotals {
        private long subscriptionCount;
        private BigDecimal billedAmount = BigDecimal.ZERO;
        private BigDecimal monthlyEquivalent = BigDecimal.ZERO;
        private BigDecimal yearlyProjectedExpenditure = BigDecimal.ZERO;
    }
}
