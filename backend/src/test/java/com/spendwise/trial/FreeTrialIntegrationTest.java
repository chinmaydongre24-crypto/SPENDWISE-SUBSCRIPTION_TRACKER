package com.spendwise.trial;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spendwise.common.enums.ReminderStatus;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.reminder.repository.ReminderRepository;
import com.spendwise.subscription.entity.Subscription;
import com.spendwise.subscription.repository.SubscriptionRepository;
import com.spendwise.trial.entity.FreeTrial;
import com.spendwise.trial.repository.FreeTrialRepository;
import com.spendwise.trial.service.FreeTrialService;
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
class FreeTrialIntegrationTest {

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
    private FreeTrialRepository freeTrialRepository;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private FreeTrialService freeTrialService;

    @Test
    void createsOwnerScopedTrialAndDeduplicatesExpirationReminders() throws Exception {
        TestUser owner = registerAndLogin();
        UUID categoryId = createCategory(owner);
        JsonNode subscriptionJson = createSubscription(owner, categoryId, "Trial video service", "ACTIVE");
        UUID subscriptionId = UUID.fromString(subscriptionJson.get("id").asText());
        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        JsonNode trial = createTrial(owner, subscriptionId, today, today.plusDays(4), false, "19.99", false);
        UUID trialId = UUID.fromString(trial.get("id").asText());

        org.assertj.core.api.Assertions.assertThat(trial.get("status").asText()).isEqualTo("ACTIVE_TRIAL");
        org.assertj.core.api.Assertions.assertThat(trial.get("remainingDays").asLong()).isEqualTo(4);
        org.assertj.core.api.Assertions.assertThat(trial.get("paymentDetailsProvided").asBoolean()).isFalse();
        org.assertj.core.api.Assertions.assertThat(trial.get("autoRenewal").asBoolean()).isFalse();
        org.assertj.core.api.Assertions.assertThat(
                reminderRepository.findAllByFreeTrial_IdAndStatus(trialId, ReminderStatus.PENDING))
                .hasSize(2);
        org.assertj.core.api.Assertions.assertThat(subscriptionRepository
                .findByIdAndUser_Id(subscriptionId, userId(owner)).orElseThrow().getStatus())
                .isEqualTo(SubscriptionStatus.PAUSED);
        org.assertj.core.api.Assertions.assertThat(subscriptionRepository
                .findByIdAndUser_Id(subscriptionId, userId(owner)).orElseThrow().getAmount())
                .isEqualByComparingTo("10.00");

        mockMvc.perform(get("/api/trials").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(trialId.toString()));
        mockMvc.perform(get("/api/dashboard").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.freeTrialSummary.upcomingExpirationCount").value(1))
                .andExpect(jsonPath("$.freeTrialSummary.upcomingTrials[0].remainingDays").value(4));

        postTrial(owner, subscriptionId, today, today.plusDays(4), false, "19.99", false)
                .andExpect(status().isConflict());
        org.assertj.core.api.Assertions.assertThat(
                reminderRepository.findAllByFreeTrial_IdAndStatus(trialId, ReminderStatus.PENDING))
                .hasSize(2);

        TestUser otherUser = registerAndLogin();
        MvcResult otherUserCsrf = csrf(otherUser.session());
        mockMvc.perform(post("/api/trials/{id}/cancel", trialId)
                        .session(otherUser.session())
                        .cookie(otherUserCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", otherUserCsrf.getResponse()
                                .getCookie("XSRF-TOKEN").getValue()))
                .andExpect(status().isNotFound());
    }

    @Test
    void manualConversionUpdatesTheLinkedSubscriptionAndDoesNotAutoConvert() throws Exception {
        TestUser owner = registerAndLogin();
        UUID categoryId = createCategory(owner);
        JsonNode subscriptionJson = createSubscription(owner, categoryId, "Manual conversion", "ACTIVE");
        UUID subscriptionId = UUID.fromString(subscriptionJson.get("id").asText());
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        JsonNode trial = createTrial(owner, subscriptionId, today, today.plusDays(10), true, "24.50", true);
        UUID trialId = UUID.fromString(trial.get("id").asText());

        mockMvc.perform(get("/api/trials").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE_TRIAL"));
        org.assertj.core.api.Assertions.assertThat(subscriptionRepository
                .findByIdAndUser_Id(subscriptionId, userId(owner)).orElseThrow().getStatus())
                .isEqualTo(SubscriptionStatus.PAUSED);

        MvcResult csrf = csrf(owner.session());
        mockMvc.perform(post("/api/trials/{id}/convert", trialId)
                        .session(owner.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONVERTED"));

        Subscription converted = subscriptionRepository.findByIdAndUser_Id(subscriptionId, userId(owner))
                .orElseThrow();
        org.assertj.core.api.Assertions.assertThat(converted.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        org.assertj.core.api.Assertions.assertThat(converted.getAmount()).isEqualByComparingTo("24.50");
        org.assertj.core.api.Assertions.assertThat(converted.isAutoRenewal()).isTrue();
        org.assertj.core.api.Assertions.assertThat(converted.getNextRenewalDate()).isEqualTo(today.plusDays(10));
        org.assertj.core.api.Assertions.assertThat(
                reminderRepository.findAllByFreeTrial_IdAndStatus(trialId, ReminderStatus.DISMISSED))
                .hasSize(2);
    }

    @Test
    void cancellationStopsRenewalAndSetsTheLinkedSubscriptionCancelled() throws Exception {
        TestUser owner = registerAndLogin();
        UUID categoryId = createCategory(owner);
        JsonNode subscriptionJson = createSubscription(owner, categoryId, "Cancelled trial", "ACTIVE");
        UUID subscriptionId = UUID.fromString(subscriptionJson.get("id").asText());
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        JsonNode trial = createTrial(owner, subscriptionId, today, today.plusDays(8), true, "8.00", true);
        MvcResult csrf = csrf(owner.session());

        mockMvc.perform(post("/api/trials/{id}/cancel", trial.get("id").asText())
                        .session(owner.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        Subscription cancelled = subscriptionRepository.findByIdAndUser_Id(subscriptionId, userId(owner))
                .orElseThrow();
        org.assertj.core.api.Assertions.assertThat(cancelled.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        org.assertj.core.api.Assertions.assertThat(cancelled.isAutoRenewal()).isFalse();
    }

    @Test
    void expiredTrialIsMaterializedWithoutConvertingItsSubscription() throws Exception {
        TestUser owner = registerAndLogin();
        UUID categoryId = createCategory(owner);
        JsonNode subscriptionJson = createSubscription(owner, categoryId, "Expired trial", "ACTIVE");
        UUID subscriptionId = UUID.fromString(subscriptionJson.get("id").asText());
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        JsonNode trialJson = createTrial(owner, subscriptionId, today.minusDays(8), today, true, "12.00", true);
        FreeTrial trial = freeTrialRepository.findByIdAndUser_Id(
                UUID.fromString(trialJson.get("id").asText()), userId(owner)).orElseThrow();
        trial.setEndsAt(today.minusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC));
        freeTrialRepository.saveAndFlush(trial);

        mockMvc.perform(get("/api/trials").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("EXPIRED"))
                .andExpect(jsonPath("$[0].remainingDays").value(0));
        Subscription expired = subscriptionRepository.findByIdAndUser_Id(subscriptionId, userId(owner))
                .orElseThrow();
        org.assertj.core.api.Assertions.assertThat(expired.getStatus()).isEqualTo(SubscriptionStatus.EXPIRED);
        org.assertj.core.api.Assertions.assertThat(expired.isAutoRenewal()).isFalse();
    }

    @Test
    void dueTrialReminderCreatesOneNotificationAndCanBeRead() throws Exception {
        TestUser owner = registerAndLogin();
        UUID categoryId = createCategory(owner);
        JsonNode subscriptionJson = createSubscription(owner, categoryId, "Reminder trial", "ACTIVE");
        UUID subscriptionId = UUID.fromString(subscriptionJson.get("id").asText());
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        JsonNode trial = createTrial(owner, subscriptionId, today.minusDays(7), today, false, "5.00", false);
        UUID trialId = UUID.fromString(trial.get("id").asText());

        freeTrialService.dispatchDueReminders();
        freeTrialService.dispatchDueReminders();

        MvcResult notifications = mockMvc.perform(get("/api/notifications").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("FREE_TRIAL_EXPIRING"))
                .andExpect(jsonPath("$[0].read").value(false))
                .andReturn();
        String notificationId = objectMapper.readTree(notifications.getResponse().getContentAsByteArray())
                .get(0).get("id").asText();
        org.assertj.core.api.Assertions.assertThat(
                reminderRepository.findAllByFreeTrial_IdAndStatus(trialId, ReminderStatus.SENT))
                .hasSize(1);

        MvcResult csrf = csrf(owner.session());
        mockMvc.perform(patch("/api/notifications/{id}/read", notificationId)
                        .session(owner.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/notifications").session(owner.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].read").value(true));
    }

    private TestUser registerAndLogin() throws Exception {
        String email = "trial-" + UUID.randomUUID() + "@example.test";
        MvcResult registerCsrf = csrf(null);
        mockMvc.perform(post("/api/auth/register")
                        .cookie(registerCsrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", registerCsrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterPayload(email, PASSWORD, "Trial Test User"))))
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
                        .content(objectMapper.writeValueAsString(new CategoryPayload("Trials", "#7355ED"))))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(response.getResponse().getContentAsByteArray())
                .get("id").asText());
    }

    private JsonNode createSubscription(TestUser user, UUID categoryId, String name, String status)
            throws Exception {
        MvcResult csrf = csrf(user.session());
        MvcResult response = mockMvc.perform(post("/api/subscriptions")
                        .session(user.session())
                        .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                        .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubscriptionPayload(
                                name, name + " provider", categoryId, status))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(response.getResponse().getContentAsByteArray());
    }

    private JsonNode createTrial(
            TestUser user,
            UUID subscriptionId,
            LocalDate startDate,
            LocalDate endDate,
            boolean paymentDetailsProvided,
            String expectedPrice,
            boolean autoRenewal) throws Exception {
        MvcResult response = postTrial(
                user, subscriptionId, startDate, endDate, paymentDetailsProvided, expectedPrice, autoRenewal)
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(response.getResponse().getContentAsByteArray());
    }

    private org.springframework.test.web.servlet.ResultActions postTrial(
            TestUser user,
            UUID subscriptionId,
            LocalDate startDate,
            LocalDate endDate,
            boolean paymentDetailsProvided,
            String expectedPrice,
            boolean autoRenewal) throws Exception {
        MvcResult csrf = csrf(user.session());
        return mockMvc.perform(post("/api/trials")
                .session(user.session())
                .cookie(csrf.getResponse().getCookie("XSRF-TOKEN"))
                .header("X-XSRF-TOKEN", csrf.getResponse().getCookie("XSRF-TOKEN").getValue())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new TrialPayload(
                        subscriptionId, startDate, endDate, paymentDetailsProvided, expectedPrice, autoRenewal))));
    }

    private MvcResult csrf(MockHttpSession session) throws Exception {
        MockHttpServletRequestBuilder request = get("/api/auth/csrf");
        if (session != null) {
            request.session(session);
        }
        return mockMvc.perform(request).andExpect(status().isOk()).andReturn();
    }

    private UUID userId(TestUser user) {
        return userRepository.findByEmailIgnoreCase(user.email()).orElseThrow().getId();
    }

    private record TestUser(String email, MockHttpSession session) {
    }

    private record RegisterPayload(String email, String password, String fullName) {
    }

    private record LoginPayload(String email, String password) {
    }

    private record CategoryPayload(String name, String color) {
    }

    private record TrialPayload(
            UUID subscriptionId,
            LocalDate startDate,
            LocalDate endDate,
            boolean paymentDetailsProvided,
            String expectedPostTrialPrice,
            boolean autoRenewal) {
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
        SubscriptionPayload(String name, String provider, UUID categoryId, String status) {
            this(name, provider, "Trial integration test", categoryId, "10.00", "USD", "MONTHLY",
                    LocalDate.now(ZoneOffset.UTC).toString(),
                    LocalDate.now(ZoneOffset.UTC).plusDays(30).toString(),
                    true, "Card ending 4242", "https://provider.example.com/cancel", null, status);
        }
    }
}
