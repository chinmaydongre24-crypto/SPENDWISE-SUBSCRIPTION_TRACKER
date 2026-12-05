package com.spendwise.trial.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.spendwise.common.enums.FreeTrialStatus;
import com.spendwise.common.enums.ReminderStatus;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.reminder.entity.Reminder;
import com.spendwise.reminder.repository.ReminderRepository;
import com.spendwise.notification.service.NotificationService;
import com.spendwise.subscription.entity.Subscription;
import com.spendwise.subscription.exception.SubscriptionNotFoundException;
import com.spendwise.subscription.repository.SubscriptionRepository;
import com.spendwise.subscription.service.SubscriptionService;
import com.spendwise.trial.dto.FreeTrialRequest;
import com.spendwise.trial.dto.FreeTrialResponse;
import com.spendwise.trial.dto.TrialDashboardSummary;
import com.spendwise.trial.entity.FreeTrial;
import com.spendwise.trial.exception.FreeTrialConflictException;
import com.spendwise.trial.exception.FreeTrialNotFoundException;
import com.spendwise.trial.exception.InvalidFreeTrialException;
import com.spendwise.trial.repository.FreeTrialRepository;
import com.spendwise.user.entity.User;
import com.spendwise.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FreeTrialService {

    private static final int UPCOMING_DAYS = 30;
    private static final int DASHBOARD_LIMIT = 5;

    private final FreeTrialRepository freeTrialRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final ReminderRepository reminderRepository;
    private final NotificationService notificationService;
    private final SubscriptionService subscriptionService;

    public FreeTrialService(
            FreeTrialRepository freeTrialRepository,
            SubscriptionRepository subscriptionRepository,
            UserRepository userRepository,
            ReminderRepository reminderRepository,
            NotificationService notificationService,
            SubscriptionService subscriptionService) {
        this.freeTrialRepository = freeTrialRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.reminderRepository = reminderRepository;
        this.notificationService = notificationService;
        this.subscriptionService = subscriptionService;
    }

    @Transactional
    public List<FreeTrialResponse> list(UUID userId) {
        return freeTrialRepository.findAllByUser_IdOrderByEndsAtAsc(userId).stream()
                .map(this::response)
                .toList();
    }

    @Transactional
    public FreeTrialResponse create(UUID userId, FreeTrialRequest request) {
        validate(request);
        if (freeTrialRepository.existsBySubscription_IdAndUser_Id(request.subscriptionId(), userId)) {
            throw new FreeTrialConflictException("A free trial is already registered for this subscription.");
        }
        if (request.endDate().isBefore(LocalDate.now(ZoneOffset.UTC))) {
            throw new InvalidFreeTrialException("Trial end date cannot be in the past.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user no longer exists."));
        Subscription subscription = subscriptionRepository
                .findByIdAndUser_Id(request.subscriptionId(), userId)
                .orElseThrow(SubscriptionNotFoundException::new);
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE
                && subscription.getStatus() != SubscriptionStatus.PAUSED) {
            throw new InvalidFreeTrialException("A trial must be linked to an active or paused subscription.");
        }
        FreeTrial trial = new FreeTrial(
                user,
                subscription,
                request.startDate().atStartOfDay().toInstant(ZoneOffset.UTC),
                request.endDate().atStartOfDay().toInstant(ZoneOffset.UTC),
                request.paymentDetailsProvided(),
                request.expectedPostTrialPrice(),
                request.autoRenewal());
        subscriptionService.pauseForFreeTrial(userId, subscription.getId());
        FreeTrial saved = freeTrialRepository.save(trial);
        scheduleExpirationReminders(saved, user, subscription);
        return response(saved);
    }

    @Transactional
    public FreeTrialResponse cancel(UUID userId, UUID trialId) {
        FreeTrial trial = findOwnedTrial(userId, trialId);
        refreshStatus(trial);
        requireActive(trial);
        trial.setStatus(FreeTrialStatus.CANCELLED);
        subscriptionService.closeFreeTrial(userId, trial.getSubscriptionId(), SubscriptionStatus.CANCELLED);
        dismissPendingReminders(trial);
        return response(trial);
    }

    @Transactional
    public FreeTrialResponse convert(UUID userId, UUID trialId) {
        FreeTrial trial = findOwnedTrial(userId, trialId);
        refreshStatus(trial);
        requireActive(trial);
        subscriptionService.convertFreeTrial(
                userId,
                trial.getSubscriptionId(),
                trial.getExpectedPostTrialPrice(),
                date(trial.getStartsAt()),
                date(trial.getEndsAt()),
                trial.isAutoRenewal());
        trial.setStatus(FreeTrialStatus.CONVERTED);
        trial.setConvertedAt(Instant.now());
        dismissPendingReminders(trial);
        return response(trial);
    }

    @Transactional
    public TrialDashboardSummary dashboardSummary(UUID userId) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        List<FreeTrial> active = freeTrialRepository
                .findAllByUser_IdAndStatusOrderByEndsAtAsc(userId, FreeTrialStatus.ACTIVE_TRIAL);
        List<FreeTrialResponse> upcoming = new ArrayList<>();
        long count = 0;
        for (FreeTrial trial : active) {
            refreshStatus(trial);
            if (trial.getStatus() != FreeTrialStatus.ACTIVE_TRIAL) {
                continue;
            }
            LocalDate endDate = date(trial.getEndsAt());
            if (!endDate.isBefore(today) && !endDate.isAfter(today.plusDays(UPCOMING_DAYS))) {
                count++;
                if (upcoming.size() < DASHBOARD_LIMIT) {
                    upcoming.add(response(trial));
                }
            }
        }
        return new TrialDashboardSummary(count, upcoming);
    }

    @Transactional
    public int dispatchDueReminders() {
        int dispatched = 0;
        Instant now = Instant.now();
        for (Reminder reminder : reminderRepository.findDuePendingForUpdate(now)) {
            notificationService.createFreeTrialExpirationNotification(reminder);
            reminder.setStatus(ReminderStatus.SENT);
            reminder.setSentAt(now);
            dispatched++;
        }
        return dispatched;
    }

    private void scheduleExpirationReminders(FreeTrial trial, User user, Subscription subscription) {
        LocalDate endDate = date(trial.getEndsAt());
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate startDate = date(trial.getStartsAt());
        List<LocalDate> reminderDates = List.of(endDate.minusDays(3), endDate).stream().distinct().toList();
        for (LocalDate reminderDate : reminderDates) {
            Instant dueAt = reminderDate.atStartOfDay().toInstant(ZoneOffset.UTC);
            if (!reminderDate.isBefore(startDate)
                    && !reminderDate.isBefore(today)
                    && !reminderRepository.existsByFreeTrial_IdAndDueAt(trial.getId(), dueAt)) {
                Reminder reminder = new Reminder(user, subscription, trial, dueAt);
                reminder.setStatus(ReminderStatus.PENDING);
                reminder.setMessage("Free trial for " + subscription.getName()
                        + " ends on " + endDate + ".");
                reminderRepository.save(reminder);
            }
        }
    }

    private void validate(FreeTrialRequest request) {
        if (request.startDate().isAfter(LocalDate.now(ZoneOffset.UTC))) {
            throw new InvalidFreeTrialException("Trial start date cannot be in the future.");
        }
        if (!request.endDate().isAfter(request.startDate())) {
            throw new InvalidFreeTrialException("Trial end date must be after its start date.");
        }
        if (request.expectedPostTrialPrice() == null
                || request.expectedPostTrialPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidFreeTrialException("Expected post-trial price must be greater than zero.");
        }
    }

    private FreeTrial findOwnedTrial(UUID userId, UUID trialId) {
        return freeTrialRepository.findByIdAndUser_Id(trialId, userId)
                .orElseThrow(FreeTrialNotFoundException::new);
    }

    private void refreshStatus(FreeTrial trial) {
        if (trial.getStatus() == FreeTrialStatus.ACTIVE_TRIAL
                && date(trial.getEndsAt()).isBefore(LocalDate.now(ZoneOffset.UTC))) {
            trial.setStatus(FreeTrialStatus.EXPIRED);
            subscriptionService.closeFreeTrial(
                    trial.getUserId(), trial.getSubscriptionId(), SubscriptionStatus.EXPIRED);
        }
    }

    private void dismissPendingReminders(FreeTrial trial) {
        reminderRepository.findAllByFreeTrial_IdAndStatus(trial.getId(), ReminderStatus.PENDING)
                .forEach(reminder -> reminder.setStatus(ReminderStatus.DISMISSED));
    }

    private void requireActive(FreeTrial trial) {
        if (trial.getStatus() != FreeTrialStatus.ACTIVE_TRIAL) {
            throw new FreeTrialConflictException("Only an active trial can be converted or cancelled.");
        }
    }

    private FreeTrialResponse response(FreeTrial trial) {
        refreshStatus(trial);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate endDate = date(trial.getEndsAt());
        long remainingDays = trial.getStatus() == FreeTrialStatus.ACTIVE_TRIAL
                ? Math.max(0, ChronoUnit.DAYS.between(today, endDate))
                : 0;
        Subscription subscription = trial.getSubscription();
        return new FreeTrialResponse(
                trial.getId(),
                subscription.getId(),
                subscription.getName(),
                subscription.getProvider(),
                subscription.getCurrency(),
                date(trial.getStartsAt()),
                endDate,
                trial.isPaymentDetailsProvided(),
                trial.getExpectedPostTrialPrice(),
                trial.isAutoRenewal(),
                trial.getStatus(),
                remainingDays);
    }

    private LocalDate date(Instant instant) {
        return instant.atZone(ZoneOffset.UTC).toLocalDate();
    }
}
