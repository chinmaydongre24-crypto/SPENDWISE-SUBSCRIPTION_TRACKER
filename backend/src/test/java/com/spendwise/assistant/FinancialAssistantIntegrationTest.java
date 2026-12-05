package com.spendwise.assistant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class FinancialAssistantIntegrationTest {

    private static final String PASSWORD = "Correct-Horse-Battery-42";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void insightsAndChatUseOwnerDataAndKeepCurrenciesSeparateWhenAiIsDisabled() throws Exception {
        mockMvc.perform(get("/api/assistant/insights")).andExpect(status().isUnauthorized());
        MvcResult anonymousCsrf = csrf(null);
        mockMvc.perform(post("/api/assistant/chat")
                        .cookie(anonymousCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", anonymousCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"How much do I spend?\"}"))
                .andExpect(status().isUnauthorized());

        TestUser owner = registerAndLogin();
        UUID categoryId = createCategory(owner);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        createSubscription(owner, categoryId, "Stream Plus", "15.00", "USD", today.plusDays(3));
        createSubscription(owner, categoryId, "Stream Plus", "15.99", "USD", today.plusDays(12));
        createSubscription(owner, categoryId, "Work Suite", "40.00", "USD", today.plusDays(45));
        createSubscription(owner, categoryId, "India Music", "500.00", "INR", today.plusDays(5));

        MvcResult insightsResult = mockMvc.perform(get("/api/assistant/insights")
                        .session(owner.session())
                        .param("currency", "USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aiAvailable").value(false))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.spendingSummary.monthlyRecurringExpenditure").value(70.99))
                .andExpect(jsonPath("$.spendingSummary.yearlyProjectedExpenditure").value(851.88))
                .andExpect(jsonPath("$.upcomingRenewals.length()").value(2))
                .andExpect(jsonPath("$.activeSubscriptionsByMonthlyCost.length()").value(3))
                .andExpect(jsonPath("$.similarSubscriptions.length()").isNotEmpty())
                .andExpect(jsonPath("$.forecast.projectedNextMonthRecordedSpend").value(0))
                .andReturn();
        JsonNode insight = objectMapper.readTree(insightsResult.getResponse().getContentAsByteArray());
        org.assertj.core.api.Assertions.assertThat(insight.get("availableCurrencies").toString())
                .contains("USD")
                .contains("INR");
        org.assertj.core.api.Assertions.assertThat(insight.get("savingsRecommendations").toString())
                .contains("REVIEW_ONLY");
        org.assertj.core.api.Assertions.assertThat(insight.toString()).doesNotContain("500.0000");

        mockMvc.perform(get("/api/assistant/insights")
                        .session(owner.session())
                        .param("currency", "INR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spendingSummary.monthlyRecurringExpenditure").value(500.0))
                .andExpect(jsonPath("$.upcomingRenewals.length()").value(1));

        MvcResult chatCsrf = csrf(owner.session());
        MvcResult chatResult = mockMvc.perform(post("/api/assistant/chat")
                        .session(owner.session())
                        .cookie(chatCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", chatCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"question":"How much am I spending each month?",
                                 "currency":"USD",
                                 "history":[{"role":"USER","content":"Hello"}]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("VERIFIED_DATA"))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andReturn();
        JsonNode chat = objectMapper.readTree(chatResult.getResponse().getContentAsByteArray());
        org.assertj.core.api.Assertions.assertThat(chat.get("answer").asText())
                .contains("70.99")
                .contains("USD");
    }

    @Test
    void assistantRejectsInvalidInputAndDoesNotLeakAnotherUsersRecords() throws Exception {
        TestUser owner = registerAndLogin();
        UUID categoryId = createCategory(owner);
        createSubscription(owner, categoryId, "Private plan name", "99.00", "USD",
                LocalDate.now(ZoneOffset.UTC).plusDays(2));
        TestUser otherUser = registerAndLogin();

        MvcResult otherInsights = mockMvc.perform(get("/api/assistant/insights").session(otherUser.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spendingSummary.monthlyRecurringExpenditure").value(0))
                .andExpect(jsonPath("$.activeSubscriptionsByMonthlyCost").isEmpty())
                .andReturn();
        org.assertj.core.api.Assertions.assertThat(otherInsights.getResponse().getContentAsString())
                .doesNotContain("Private plan name");

        MvcResult csrf = csrf(owner.session());
        mockMvc.perform(post("/api/assistant/chat")
                        .session(owner.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"\",\"history\":[]}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/assistant/insights")
                        .session(owner.session())
                        .param("currency", "NOT_A_CURRENCY"))
                .andExpect(status().isBadRequest());
    }

    private TestUser registerAndLogin() throws Exception {
        String email = "assistant-" + UUID.randomUUID() + "@example.test";
        MvcResult registerCsrf = csrf(null);
        mockMvc.perform(post("/api/auth/register")
                        .cookie(registerCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", registerCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterPayload(email, PASSWORD, "Assistant Test User"))))
                .andExpect(status().isCreated());

        MvcResult loginCsrf = csrf(null);
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .cookie(loginCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", loginCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginPayload(email, PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();
        return new TestUser(email, (MockHttpSession) login.getRequest().getSession(false));
    }

    private UUID createCategory(TestUser user) throws Exception {
        MvcResult csrf = csrf(user.session());
        MvcResult response = mockMvc.perform(post("/api/categories")
                        .session(user.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Assistant test\",\"color\":\"#7355ED\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(response.getResponse().getContentAsByteArray())
                .get("id").asText());
    }

    private void createSubscription(
            TestUser user, UUID categoryId, String name, String amount, String currency, LocalDate billingDate)
            throws Exception {
        MvcResult csrf = csrf(user.session());
        String body = objectMapper.writeValueAsString(new SubscriptionPayload(
                name,
                name + " provider",
                "Assistant integration record",
                categoryId,
                amount,
                currency,
                "MONTHLY",
                LocalDate.now(ZoneOffset.UTC).toString(),
                billingDate.toString(),
                true,
                "Card details omitted",
                null,
                null,
                "ACTIVE"));
        mockMvc.perform(post("/api/subscriptions")
                        .session(user.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    private MvcResult csrf(MockHttpSession session) throws Exception {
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
