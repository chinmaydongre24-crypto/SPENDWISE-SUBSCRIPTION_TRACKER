package com.spendwise.subscription;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import com.spendwise.common.enums.PaymentStatus;
import com.spendwise.payment.entity.SubscriptionPaymentHistory;
import com.spendwise.payment.repository.SubscriptionPaymentHistoryRepository;
import com.spendwise.subscription.entity.Subscription;
import com.spendwise.subscription.repository.SubscriptionRepository;
import com.spendwise.user.entity.User;
import com.spendwise.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SubscriptionIntegrationTest {

    private static final String PASSWORD = "Correct-Horse-Battery-42";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private SubscriptionPaymentHistoryRepository paymentHistoryRepository;

    @Test
    void dashboardAndAnalyticsAggregateOwnerDataByCurrencyAndNormalizeCycles() throws Exception {
        TestUser owner = registerAndLogin("dashboard");
        UUID categoryId = createCategory(owner, "Digital services");
        LocalDate today = LocalDate.now();

        JsonNode weekly = createSubscription(owner, categoryId, "Weekly plan", "Weekly Co", "12.50",
                "ACTIVE", "USD", "WEEKLY", today.plusDays(2));
        createSubscription(owner, categoryId, "Monthly plan", "Monthly Co", "12.00",
                "ACTIVE", "USD", "MONTHLY", today.plusDays(10));
        createSubscription(owner, categoryId, "Quarterly plan", "Quarterly Co", "120.00",
                "ACTIVE", "USD", "QUARTERLY", today.plusDays(20));
        createSubscription(owner, categoryId, "Yearly plan", "Yearly Co", "120.00",
                "ACTIVE", "USD", "YEARLY", today.plusDays(40));
        createSubscription(owner, categoryId, "India plan", "India Co", "500.00",
                "ACTIVE", "INR", "MONTHLY", today.plusDays(3));
        createSubscription(owner, categoryId, "Cancelled plan", "Former Co", "24.00",
                "CANCELLED", "USD", "MONTHLY", today.plusDays(1));
        createSubscription(owner, categoryId, "Paused plan", "Paused Co", "25.00",
                "PAUSED", "USD", "MONTHLY", today.plusDays(1));

        User user = userRepository.findByEmailIgnoreCase(owner.email()).orElseThrow();
        Subscription weeklySubscription = subscriptionRepository
                .findByIdAndUser_Id(UUID.fromString(weekly.get("id").asText()), user.getId()).orElseThrow();
        SubscriptionPaymentHistory payment = new SubscriptionPaymentHistory(
                user, weeklySubscription, new BigDecimal("42.50"), "USD", PaymentStatus.SUCCEEDED);
        payment.setPaidAt(Instant.now());
        paymentHistoryRepository.saveAndFlush(payment);

        MvcResult dashboard = mockMvc.perform(get("/api/dashboard").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upcomingPayments.length()").value(4))
                .andExpect(jsonPath("$.monthlySpending.length()").value(5))
                .andExpect(jsonPath("$.recentActivity[0].type").value("PAYMENT"))
                .andReturn();

        JsonNode dashboardJson = objectMapper.readTree(dashboard.getResponse().getContentAsByteArray());
        JsonNode usd = metricForCurrency(dashboardJson.get("currencies"), "USD");
        org.assertj.core.api.Assertions.assertThat(usd.get("activeSubscriptions").asLong()).isEqualTo(4);
        org.assertj.core.api.Assertions.assertThat(usd.get("upcomingRenewalCount").asLong()).isEqualTo(3);
        org.assertj.core.api.Assertions.assertThat(usd.get("cancelledSubscriptions").asLong()).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(usd.get("monthlyRecurringExpenditure").decimalValue())
                .isEqualByComparingTo("116.1667");
        org.assertj.core.api.Assertions.assertThat(usd.get("yearlyProjectedExpenditure").decimalValue())
                .isEqualByComparingTo("1394.0000");
        org.assertj.core.api.Assertions.assertThat(usd.get("estimatedMonthlySavings").decimalValue())
                .isEqualByComparingTo("24.0000");
        JsonNode inr = metricForCurrency(dashboardJson.get("currencies"), "INR");
        org.assertj.core.api.Assertions.assertThat(inr.get("monthlyRecurringExpenditure").decimalValue())
                .isEqualByComparingTo("500.0000");
        JsonNode mostExpensiveUsd = null;
        for (JsonNode candidate : dashboardJson.get("mostExpensiveSubscriptions")) {
            if (candidate.get("currency").asText().equals("USD")) {
                mostExpensiveUsd = candidate;
                break;
            }
        }
        org.assertj.core.api.Assertions.assertThat(mostExpensiveUsd).isNotNull();
        org.assertj.core.api.Assertions.assertThat(mostExpensiveUsd.get("name").asText())
                .isEqualTo("Weekly plan");

        MvcResult analytics = mockMvc.perform(get("/api/analytics").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spendingTrends").isArray())
                .andExpect(jsonPath("$.categoryComparison.length()").value(2))
                .andExpect(jsonPath("$.statusDistribution").isArray())
                .andExpect(jsonPath("$.billingCycleComparison").isArray())
                .andReturn();
        JsonNode analyticsJson = objectMapper.readTree(analytics.getResponse().getContentAsByteArray());
        String currentMonth = java.time.YearMonth.now().toString();
        JsonNode currentTrend = null;
        for (JsonNode trend : analyticsJson.get("spendingTrends")) {
            if (trend.get("currency").asText().equals("USD")
                    && trend.get("month").asText().equals(currentMonth)) {
                currentTrend = trend;
                break;
            }
        }
        org.assertj.core.api.Assertions.assertThat(currentTrend).isNotNull();
        org.assertj.core.api.Assertions.assertThat(currentTrend.get("amount").decimalValue())
                .isEqualByComparingTo("42.5000");
    }

    @Test
    void dashboardAndAnalyticsRequireAuthenticationAndReturnEmptyCollections() throws Exception {
        mockMvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/analytics")).andExpect(status().isUnauthorized());

        TestUser user = registerAndLogin("empty-dashboard");
        mockMvc.perform(get("/api/dashboard").session(user.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currencies").isEmpty())
                .andExpect(jsonPath("$.monthlySpending").isEmpty())
                .andExpect(jsonPath("$.categorySpending").isEmpty())
                .andExpect(jsonPath("$.upcomingPayments").isEmpty())
                .andExpect(jsonPath("$.recentActivity").isEmpty());
        mockMvc.perform(get("/api/analytics").session(user.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currencies").isEmpty())
                .andExpect(jsonPath("$.spendingTrends").isEmpty())
                .andExpect(jsonPath("$.categoryComparison").isEmpty());
    }

    @Test
    void ownerCanCreateSearchFilterSortUpdateAndDeleteSubscriptions() throws Exception {
        TestUser owner = registerAndLogin("owner");
        UUID categoryId = createCategory(owner, "Entertainment");

        JsonNode created = createSubscription(owner, categoryId, "Video Plus", "StreamCo", "15.99", "ACTIVE");
        String subscriptionId = created.get("id").asText();
        org.assertj.core.api.Assertions.assertThat(subscriptionId).isNotBlank();
        org.assertj.core.api.Assertions.assertThat(created.get("currency").asText()).isEqualTo("USD");
        org.assertj.core.api.Assertions.assertThat(created.get("categoryName").asText()).isEqualTo("Entertainment");
        org.assertj.core.api.Assertions.assertThat(created.get("autoRenewal").asBoolean()).isTrue();
        org.assertj.core.api.Assertions.assertThat(created.has("passwordHash")).isFalse();

        createSubscription(owner, categoryId, "Music Plus", "Melody", "9.50", "PAUSED");

        mockMvc.perform(get("/api/subscriptions").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].name").exists());

        mockMvc.perform(get("/api/subscriptions")
                        .session(owner.session())
                        .param("search", "stream"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].provider").value("StreamCo"));

        mockMvc.perform(get("/api/subscriptions")
                        .session(owner.session())
                        .param("search", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(get("/api/subscriptions")
                        .session(owner.session())
                        .param("sortBy", "name desc; delete from users"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/subscriptions")
                        .session(owner.session())
                        .param("categoryId", categoryId.toString())
                        .param("sortBy", "amount")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Video Plus"));

        mockMvc.perform(get("/api/subscriptions")
                        .session(owner.session())
                        .param("status", "PAUSED")
                        .param("sortBy", "amount")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Music Plus"));

        mockMvc.perform(get("/api/subscriptions/{id}", subscriptionId).session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Video Plus"));

        MvcResult updateCsrf = fetchCsrf(owner.session());
        mockMvc.perform(put("/api/subscriptions/{id}", subscriptionId)
                        .session(owner.session())
                        .cookie(updateCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", updateCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(subscriptionPayload(
                                categoryId, "Video Plus Max", "StreamCo", "19.99", "CANCELLED")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Video Plus Max"))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.amount").value(19.99))
                .andExpect(jsonPath("$.paymentMethodDescription").value("Card ending 4242"))
                .andExpect(jsonPath("$.autoRenewal").value(true));

        MvcResult deleteCsrf = fetchCsrf(owner.session());
        mockMvc.perform(delete("/api/subscriptions/{id}", subscriptionId)
                        .session(owner.session())
                        .cookie(deleteCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", deleteCsrf.getResponse().getCookie("XSRF-TOKEN").getValue()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/subscriptions/{id}", subscriptionId).session(owner.session()))
                .andExpect(status().isNotFound());
    }

    @Test
    void subscriptionsAndCategoriesAreIsolatedBetweenUsers() throws Exception {
        TestUser first = registerAndLogin("first");
        TestUser second = registerAndLogin("second");
        UUID firstCategory = createCategory(first, "Personal");
        UUID secondCategory = createCategory(second, "Personal");
        JsonNode created = createSubscription(first, firstCategory, "Private Plan", "Private Provider", "4.25", "ACTIVE");
        String subscriptionId = created.get("id").asText();

        mockMvc.perform(get("/api/subscriptions").session(second.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/subscriptions/{id}", subscriptionId).session(second.session()))
                .andExpect(status().isNotFound());

        MvcResult secondCsrf = fetchCsrf(second.session());
        mockMvc.perform(put("/api/subscriptions/{id}", subscriptionId)
                        .session(second.session())
                        .cookie(secondCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", secondCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(subscriptionPayload(secondCategory, "Hijack", "Provider", "2.00", "ACTIVE")))
                .andExpect(status().isNotFound());

        MvcResult crossCategoryCsrf = fetchCsrf(first.session());
        mockMvc.perform(post("/api/subscriptions")
                        .session(first.session())
                        .cookie(crossCategoryCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", crossCategoryCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(subscriptionPayload(secondCategory, "Cross Category", "Provider", "2.00", "ACTIVE")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void subscriptionRequestsRequireAuthenticationAndValidateInput() throws Exception {
        mockMvc.perform(get("/api/subscriptions"))
                .andExpect(status().isUnauthorized());

        TestUser user = registerAndLogin("validation");
        UUID categoryId = createCategory(user, "Tools");
        MvcResult csrf = fetchCsrf(user.session());
        mockMvc.perform(post("/api/subscriptions")
                        .session(user.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(subscriptionPayload(categoryId, "Invalid Date", "Provider", "2.00", "ACTIVE")
                                .replace("2026-01-03", "2024-01-03")
                                .replace("2026-01-01", "2025-01-01")))
                .andExpect(status().isBadRequest());

        MvcResult badSortCsrf = fetchCsrf(user.session());
        mockMvc.perform(get("/api/subscriptions")
                        .session(user.session())
                        .param("sortBy", "password"))
                .andExpect(status().isBadRequest());
    }

    private TestUser registerAndLogin(String prefix) throws Exception {
        String email = prefix + "-" + UUID.randomUUID() + "@example.com";
        MvcResult registerCsrf = fetchCsrf(null);
        mockMvc.perform(post("/api/auth/register")
                        .cookie(registerCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", registerCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterPayload(email, PASSWORD, prefix + " Test User"))))
                .andExpect(status().isCreated());

        MvcResult loginCsrf = fetchCsrf(null);
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .cookie(loginCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", loginCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginPayload(email, PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();
        return new TestUser(email, (MockHttpSession) login.getRequest().getSession(false));
    }

    private JsonNode metricForCurrency(JsonNode metrics, String currency) {
        for (JsonNode metric : metrics) {
            if (metric.get("currency").asText().equals(currency)) {
                return metric;
            }
        }
        throw new AssertionError("Missing metrics for " + currency);
    }

    private UUID createCategory(TestUser user, String name) throws Exception {
        MvcResult csrf = fetchCsrf(user.session());
        MvcResult response = mockMvc.perform(post("/api/categories")
                        .session(user.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryPayload(name, "#7355ED"))))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(response.getResponse().getContentAsByteArray())
                .get("id").asText());
    }

    private JsonNode createSubscription(
            TestUser user, UUID categoryId, String name, String provider, String amount, String status)
            throws Exception {
        return createSubscription(
                user, categoryId, name, provider, amount, status, "USD", "MONTHLY", LocalDate.of(2026, 1, 3));
    }

    private JsonNode createSubscription(
            TestUser user,
            UUID categoryId,
            String name,
            String provider,
            String amount,
            String status,
            String currency,
            String billingCycle,
            LocalDate nextBillingDate) throws Exception {
        MvcResult csrf = fetchCsrf(user.session());
        MvcResult response = mockMvc.perform(post("/api/subscriptions")
                        .session(user.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(subscriptionPayload(categoryId, name, provider, amount, status,
                                currency, billingCycle, nextBillingDate)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(response.getResponse().getContentAsByteArray());
    }

    private String subscriptionPayload(
            UUID categoryId, String name, String provider, String amount, String status) throws Exception {
        return subscriptionPayload(categoryId, name, provider, amount, status,
                "usd", "MONTHLY", LocalDate.of(2026, 1, 3));
    }

    private String subscriptionPayload(
            UUID categoryId,
            String name,
            String provider,
            String amount,
            String status,
            String currency,
            String billingCycle,
            LocalDate nextBillingDate) throws Exception {
        return objectMapper.writeValueAsString(new SubscriptionPayload(
                name,
                provider,
                "Subscription integration test",
                categoryId,
                amount,
                currency,
                billingCycle,
                "2026-01-01",
                nextBillingDate.toString(),
                true,
                "Card ending 4242",
                "https://provider.example.com/cancel",
                "Test note",
                status));
    }

    private MvcResult fetchCsrf(MockHttpSession session) throws Exception {
        MockHttpServletRequestBuilder request = get("/api/auth/csrf");
        if (session != null) {
            request.session(session);
        }
        return mockMvc.perform(request).andExpect(status().isOk()).andReturn();
    }

    private record TestUser(String email, MockHttpSession session) {
    }

    private record RegisterPayload(String email, String password, String fullName) {
    }

    private record LoginPayload(String email, String password) {
    }

    private record CategoryPayload(String name, String color) {
    }

    private record SubscriptionPayload(
            String name,
            String provider,
            String description,
            UUID categoryId,
            String amount,
            String currency,
            String billingCycle,
            String startDate,
            String nextBillingDate,
            boolean autoRenewal,
            String paymentMethodDescription,
            String cancellationUrl,
            String notes,
            String status) {
    }
}
