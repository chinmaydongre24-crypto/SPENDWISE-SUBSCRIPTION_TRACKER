package com.spendwise.assistant.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.Currency;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spendwise.analytics.dto.AnalyticsResponse;
import com.spendwise.assistant.dto.AssistantChatRequest;
import com.spendwise.assistant.dto.AssistantChatResponse;
import com.spendwise.assistant.dto.AssistantChatRequest.HistoryMessage;
import com.spendwise.assistant.dto.AssistantInsightsResponse;
import com.spendwise.assistant.dto.AssistantInsightsResponse.Forecast;
import com.spendwise.assistant.dto.AssistantInsightsResponse.Insight;
import com.spendwise.assistant.dto.AssistantInsightsResponse.Recommendation;
import com.spendwise.assistant.dto.AssistantInsightsResponse.SimilarSubscriptions;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.dashboard.dto.DashboardResponse;
import com.spendwise.dashboard.dto.DashboardResponse.CurrencyMetrics;
import com.spendwise.dashboard.dto.DashboardResponse.SubscriptionSpend;
import com.spendwise.dashboard.service.DashboardService;
import com.spendwise.subscription.exception.InvalidSubscriptionException;
import com.spendwise.user.entity.User;
import com.spendwise.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FinancialAssistantService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal TWELVE = new BigDecimal("12");
    private static final int SCALE = 4;

    private final DashboardService dashboardService;
    private final AssistantLanguageModel languageModel;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public FinancialAssistantService(
            DashboardService dashboardService,
            AssistantLanguageModel languageModel,
            UserRepository userRepository,
            ObjectMapper objectMapper) {
        this.dashboardService = dashboardService;
        this.languageModel = languageModel;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AssistantInsightsResponse insights(UUID userId, String requestedCurrency) {
        DashboardResponse dashboard = dashboardService.getDashboard(userId);
        AnalyticsResponse analytics = dashboardService.getAnalytics(userId);
        String currency = selectCurrency(userId, requestedCurrency, dashboard.currencies());
        CurrencyMetrics metrics = dashboard.currencies().stream()
                .filter(item -> item.currency().equals(currency))
                .findFirst()
                .orElseGet(() -> emptyMetrics(currency));
        List<DashboardResponse.SubscriptionSpend> expensive = dashboard.mostExpensiveSubscriptions().stream()
                .filter(item -> item.currency().equals(currency))
                .toList();
        List<DashboardResponse.UpcomingPayment> renewals = dashboard.upcomingPayments().stream()
                .filter(item -> item.currency().equals(currency))
                .toList();
        List<AnalyticsResponse.SpendingTrend> trends = analytics.spendingTrends().stream()
                .filter(item -> item.currency().equals(currency))
                .sorted(java.util.Comparator.comparing(AnalyticsResponse.SpendingTrend::month))
                .toList();
        List<SubscriptionSpend> activePlans = dashboard.monthlySpending().stream()
                .filter(item -> item.currency().equals(currency))
                .filter(item -> item.status() == SubscriptionStatus.ACTIVE)
                .toList();
        List<SimilarSubscriptions> similar = similarSubscriptions(activePlans, currency);
        Forecast forecast = forecast(trends);
        return new AssistantInsightsResponse(
                languageModel.isAvailable(),
                currency,
                availableCurrencies(userId, dashboard.currencies()),
                dashboard.asOfDate(),
                metrics,
                activePlans,
                expensive,
                renewals,
                trends,
                forecast,
                insights(metrics, expensive, renewals, trends, forecast, currency),
                recommendations(activePlans, similar),
                similar);
    }

    @Transactional
    public AssistantChatResponse chat(UUID userId, AssistantChatRequest request) {
        AssistantInsightsResponse insights = insights(userId, request.currency());
        String context = serializeContext(insights);
        List<AssistantLanguageModel.ChatTurn> history = request.history() == null
                ? List.of()
                : request.history().stream()
                        .map(turn -> new AssistantLanguageModel.ChatTurn(
                                turn.role().name().toLowerCase(Locale.ROOT), turn.content()))
                        .toList();
        return languageModel.answer(request.question().strip(), context, history)
                .map(answer -> new AssistantChatResponse(answer, "AI", insights.currency()))
                .orElseGet(() -> new AssistantChatResponse(
                        verifiedFallback(request.question(), insights), "VERIFIED_DATA", insights.currency()));
    }

    private String selectCurrency(UUID userId, String requestedCurrency, List<CurrencyMetrics> currencies) {
        if (requestedCurrency != null && !requestedCurrency.isBlank()) {
            String currency = requestedCurrency.toUpperCase(Locale.ROOT);
            try {
                Currency.getInstance(currency);
            } catch (IllegalArgumentException exception) {
                throw new InvalidSubscriptionException("Currency must be a supported ISO 4217 code.");
            }
            return currency;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user no longer exists."));
        return currencies.stream()
                .map(CurrencyMetrics::currency)
                .filter(user.getDefaultCurrency()::equals)
                .findFirst()
                .orElseGet(() -> currencies.stream()
                        .map(CurrencyMetrics::currency)
                        .findFirst()
                        .orElse(user.getDefaultCurrency()));
    }

    private List<String> availableCurrencies(UUID userId, List<CurrencyMetrics> currencies) {
        List<String> values = currencies.stream()
                .map(CurrencyMetrics::currency)
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        String defaultCurrency = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user no longer exists."))
                .getDefaultCurrency();
        if (!values.contains(defaultCurrency)) {
            values.add(defaultCurrency);
            values.sort(String::compareTo);
        }
        return List.copyOf(values);
    }

    private Forecast forecast(List<AnalyticsResponse.SpendingTrend> trends) {
        if (trends.isEmpty()) {
            return new Forecast(ZERO, ZERO, ZERO,
                    "No successful payment history is recorded for this currency.");
        }
        List<AnalyticsResponse.SpendingTrend> recent = trends.size() <= 3
                ? trends
                : trends.subList(trends.size() - 3, trends.size());
        BigDecimal average = recent.stream()
                .map(AnalyticsResponse.SpendingTrend::amount)
                .reduce(ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(recent.size()), SCALE, RoundingMode.HALF_UP);
        return new Forecast(
                average,
                average,
                average.multiply(new BigDecimal("6")).setScale(SCALE, RoundingMode.HALF_UP),
                "Average of the most recent " + recent.size()
                        + " calendar months of successful recorded payments; not a guarantee.");
    }

    private List<Insight> insights(
            CurrencyMetrics metrics,
            List<SubscriptionSpend> expensive,
            List<DashboardResponse.UpcomingPayment> renewals,
            List<AnalyticsResponse.SpendingTrend> trends,
            Forecast forecast,
            String currency) {
        List<Insight> result = new ArrayList<>();
        result.add(new Insight(
                "Recurring spend",
                "Your active subscriptions total " + format(metrics.monthlyRecurringExpenditure())
                        + " per month and " + format(metrics.yearlyProjectedExpenditure())
                        + " projected per year in " + currency + ".",
                "SUMMARY"));
        result.add(new Insight(
                "Upcoming renewals",
                renewals.isEmpty()
                        ? "No renewals in this currency are due within the next 30 days."
                        : renewals.size() + " upcoming renewal" + (renewals.size() == 1 ? "" : "s")
                                + " within 30 days; the next is " + renewals.getFirst().name() + " on "
                                + renewals.getFirst().billingDate() + ".",
                "RENEWAL"));
        result.add(new Insight(
                "Cancelled-plan savings",
                "Recorded cancelled plans represent estimated savings of "
                        + format(metrics.estimatedMonthlySavings()) + " per month ("
                        + format(metrics.estimatedYearlySavings()) + " annualized) in " + currency
                        + "; these are estimates based on their listed fees.",
                "SAVINGS"));
        if (!expensive.isEmpty()) {
            SubscriptionSpend item = expensive.getFirst();
            result.add(new Insight(
                    "Highest monthly equivalent",
                    item.name() + " is your most expensive active plan at "
                            + format(item.monthlyEquivalent()) + " per month in " + currency + ".",
                    "REVIEW"));
        }
        if (!trends.isEmpty()) {
            result.add(new Insight(
                    "Six-month recorded spending",
                    "Recorded successful payments over the last six months total "
                            + format(trends.stream().map(AnalyticsResponse.SpendingTrend::amount)
                                    .reduce(ZERO, BigDecimal::add))
                            + " in " + currency + ". This history is separate from your recurring-cost projection.",
                    "TREND"));
        }
        if (forecast.projectedNextMonthRecordedSpend().signum() > 0) {
            result.add(new Insight(
                    "Recorded-payment forecast",
                    "At the recent three-month average, recorded payments would be about "
                            + format(forecast.projectedNextMonthRecordedSpend()) + " next month in " + currency
                            + ". " + forecast.basis(),
                    "FORECAST"));
        }
        return List.copyOf(result);
    }

    private List<Recommendation> recommendations(
            List<SubscriptionSpend> activePlans,
            List<SimilarSubscriptions> similar) {
        List<Recommendation> result = new ArrayList<>();
        if (activePlans.size() > 1) {
            BigDecimal average = activePlans.stream()
                    .map(SubscriptionSpend::monthlyEquivalent)
                    .reduce(ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(activePlans.size()), SCALE, RoundingMode.HALF_UP);
            activePlans.stream()
                    .filter(item -> item.monthlyEquivalent().compareTo(average) > 0)
                    .sorted(java.util.Comparator.comparing(SubscriptionSpend::monthlyEquivalent).reversed())
                    .limit(3)
                    .forEach(item -> result.add(new Recommendation(
                            "Review higher-cost plan",
                            item.name() + " is above your " + format(average)
                                    + " average monthly equivalent. Check whether its features still fit your needs; "
                                    + "this is a review suggestion, not a cancellation instruction.",
                            "REVIEW_ONLY",
                            List.of(item.name()),
                            null)));
        }
        for (SimilarSubscriptions pair : similar) {
            result.add(new Recommendation(
                    "Compare potentially similar plans",
                    pair.detail() + " Compare the services and decide whether both are useful.",
                    "REVIEW_ONLY",
                    pair.subscriptionNames(),
                    null));
        }
        return List.copyOf(result);
    }

    private List<SimilarSubscriptions> similarSubscriptions(List<SubscriptionSpend> plans, String currency) {
        List<SimilarSubscriptions> result = new ArrayList<>();
        for (int first = 0; first < plans.size(); first++) {
            for (int second = first + 1; second < plans.size(); second++) {
                SubscriptionSpend a = plans.get(first);
                SubscriptionSpend b = plans.get(second);
                String normalizedA = normalize(a.name());
                String normalizedB = normalize(b.name());
                boolean sameName = normalizedA.equals(normalizedB);
                boolean sameProviderAndCycle = normalize(a.provider()).equals(normalize(b.provider()))
                        && a.billingCycle() == b.billingCycle();
                if (!sameName && !sameProviderAndCycle && tokenSimilarity(normalizedA, normalizedB) < 0.75) {
                    continue;
                }
                result.add(new SimilarSubscriptions(
                        sameName ? "Possible duplicate subscriptions" : "Possibly similar subscriptions",
                        "These active subscriptions have similar recorded names or providers. This is a match to review, not a determination that either is unnecessary.",
                        List.of(a.name(), b.name()),
                        currency));
                if (result.size() == 5) {
                    return List.copyOf(result);
                }
            }
        }
        return List.copyOf(result);
    }

    private double tokenSimilarity(String first, String second) {
        if (first.isBlank() || second.isBlank()) {
            return 0;
        }
        java.util.Set<String> firstTokens = new java.util.HashSet<>(List.of(first.split("\\s+")));
        java.util.Set<String> secondTokens = new java.util.HashSet<>(List.of(second.split("\\s+")));
        java.util.Set<String> intersection = new java.util.HashSet<>(firstTokens);
        intersection.retainAll(secondTokens);
        java.util.Set<String> union = new java.util.HashSet<>(firstTokens);
        union.addAll(secondTokens);
        return union.isEmpty() ? 0 : (double) intersection.size() / union.size();
    }

    private String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();
    }

    private String verifiedFallback(String question, AssistantInsightsResponse data) {
        String normalized = question.toLowerCase(Locale.ROOT);
        CurrencyMetrics metrics = data.spendingSummary();
        if (containsAny(normalized, "monthly", "per month", "recurring")) {
            return "Your normalized monthly recurring expenditure is "
                    + format(metrics.monthlyRecurringExpenditure()) + " " + data.currency() + ".";
        }
        if (containsAny(normalized, "annual", "yearly", "per year")) {
            return "Your projected annual subscription expenditure is "
                    + format(metrics.yearlyProjectedExpenditure()) + " " + data.currency()
                    + ", based on current active subscriptions.";
        }
        if (containsAny(normalized, "renew", "upcoming", "next payment")) {
            return data.upcomingRenewals().isEmpty()
                    ? "There are no recorded renewals in " + data.currency()
                            + " due in the next 30 days."
                    : data.upcomingRenewals().stream()
                            .map(item -> item.name() + " on " + item.billingDate() + " ("
                                    + format(item.billedAmount()) + " " + data.currency() + ")")
                            .collect(java.util.stream.Collectors.joining("; ",
                                    "Upcoming renewals in " + data.currency() + ": ", "."));
        }
        if (containsAny(normalized, "cancel", "savings", "save")) {
            return "Recorded cancelled plans represent estimated savings of "
                    + format(metrics.estimatedMonthlySavings()) + " " + data.currency()
                    + " per month and " + format(metrics.estimatedYearlySavings())
                    + " " + data.currency() + " annualized. I have not changed or cancelled anything.";
        }
        if (containsAny(normalized, "trend", "six month", "6 month", "history")) {
            return data.sixMonthSpendingTrend().isEmpty()
                    ? "There is no successful payment history recorded for " + data.currency() + " yet."
                    : data.sixMonthSpendingTrend().stream()
                            .map(item -> item.month() + ": " + format(item.amount()) + " " + data.currency())
                            .collect(java.util.stream.Collectors.joining("; ",
                                    "Recorded successful payments over six months: ", "."));
        }
        if (containsAny(normalized, "duplicate", "similar")) {
            return data.similarSubscriptions().isEmpty()
                    ? "I found no obvious same-currency name/provider matches among active plans. That does not rule out services with different names."
                    : data.similarSubscriptions().stream()
                            .map(SimilarSubscriptions::subscriptionNames)
                            .map(names -> String.join(" and ", names))
                            .collect(java.util.stream.Collectors.joining("; ",
                                    "Potential same-currency matches to review: ", "."));
        }
        if (containsAny(normalized, "forecast", "project")) {
            return data.forecast().projectedNextMonthRecordedSpend().signum() == 0
                    ? "A recorded-payment forecast is unavailable because there is no successful payment history for "
                            + data.currency() + "."
                    : "Based on recent successful payments, the simple next-month forecast is "
                            + format(data.forecast().projectedNextMonthRecordedSpend()) + " "
                            + data.currency() + ". " + data.forecast().basis();
        }
        return "Your " + data.currency() + " overview: "
                + format(metrics.monthlyRecurringExpenditure()) + " monthly recurring and "
                + format(metrics.yearlyProjectedExpenditure()) + " projected annually; "
                + data.upcomingRenewals().size() + " renewals in the next 30 days. "
                + "Ask about spending, renewals, cancellation savings, recorded trends, forecasts, or similar plans.";
    }

    private boolean containsAny(String value, String... terms) {
        for (String term : terms) {
            if (value.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private String serializeContext(AssistantInsightsResponse insights) {
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("currency", insights.currency());
        context.put("asOfDate", insights.asOfDate());
        context.put("spendingSummary", insights.spendingSummary());
        context.put("mostExpensiveSubscriptions", insights.mostExpensiveSubscriptions().stream()
                .map(item -> Map.of(
                        "name", item.name(),
                        "provider", item.provider(),
                        "monthlyEquivalent", item.monthlyEquivalent(),
                        "currency", item.currency()))
                .toList());
        context.put("activeSubscriptionsByMonthlyCost", insights.activeSubscriptionsByMonthlyCost().stream()
                .limit(10)
                .map(item -> Map.of(
                        "name", item.name(),
                        "provider", item.provider(),
                        "category", item.category(),
                        "monthlyEquivalent", item.monthlyEquivalent(),
                        "currency", item.currency()))
                .toList());
        context.put("upcomingRenewals", insights.upcomingRenewals().stream()
                .map(item -> Map.of(
                        "name", item.name(),
                        "provider", item.provider(),
                        "billingDate", item.billingDate(),
                        "billedAmount", item.billedAmount(),
                        "currency", item.currency(),
                        "billingCycle", item.billingCycle()))
                .toList());
        context.put("sixMonthSuccessfulPaymentTrend", insights.sixMonthSpendingTrend());
        context.put("recordedPaymentForecast", insights.forecast());
        context.put("recommendations", insights.savingsRecommendations());
        context.put("similarSubscriptionSuggestions", insights.similarSubscriptions());
        try {
            return objectMapper.writeValueAsString(context);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not prepare account facts for the financial assistant.", exception);
        }
    }

    private CurrencyMetrics emptyMetrics(String currency) {
        return new CurrencyMetrics(currency, 0, ZERO, ZERO, 0, 0, ZERO, ZERO);
    }

    private String format(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
