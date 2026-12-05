package com.spendwise.subscription.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Locale;
import java.util.UUID;

import com.spendwise.category.entity.Category;
import com.spendwise.category.repository.CategoryRepository;
import com.spendwise.common.enums.FreeTrialStatus;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.subscription.dto.SubscriptionPageResponse;
import com.spendwise.subscription.dto.SubscriptionRequest;
import com.spendwise.subscription.dto.SubscriptionResponse;
import com.spendwise.subscription.entity.Subscription;
import com.spendwise.subscription.exception.CategoryNotFoundException;
import com.spendwise.subscription.exception.InvalidSubscriptionException;
import com.spendwise.subscription.exception.SubscriptionNotFoundException;
import com.spendwise.subscription.exception.SubscriptionConflictException;
import com.spendwise.subscription.repository.SubscriptionRepository;
import com.spendwise.trial.repository.FreeTrialRepository;
import com.spendwise.user.entity.User;
import com.spendwise.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final FreeTrialRepository freeTrialRepository;

    public SubscriptionService(
            SubscriptionRepository subscriptionRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            FreeTrialRepository freeTrialRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.freeTrialRepository = freeTrialRepository;
    }

    @Transactional(readOnly = true)
    public SubscriptionPageResponse list(
            UUID userId,
            String search,
            UUID categoryId,
            SubscriptionStatus status,
            String sortBy,
            String direction,
            int page,
            int size) {
        if (page < 0) {
            throw new InvalidSubscriptionException("Page must be zero or greater.");
        }
        if (size < 1 || size > 100) {
            throw new InvalidSubscriptionException("Page size must be between 1 and 100.");
        }

        String property = switch (sortBy == null ? "nextBillingDate" : sortBy) {
            case "name" -> "name";
            case "amount" -> "amount";
            case "nextBillingDate" -> "nextRenewalDate";
            default -> throw new InvalidSubscriptionException(
                    "Sort by name, amount, or nextBillingDate.");
        };
        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction == null ? "asc" : direction);
        } catch (IllegalArgumentException exception) {
            throw new InvalidSubscriptionException("Sort direction must be asc or desc.");
        }
        Pageable pageable = PageRequest.of(
                page, size, Sort.by(sortDirection, property));

        Specification<Subscription> specification = (root, query, builder) -> {
            var predicates = builder.conjunction();
            predicates = builder.and(predicates, builder.equal(root.get("userId"), userId));
            if (categoryId != null) {
                predicates = builder.and(predicates, builder.equal(root.get("categoryId"), categoryId));
            }
            if (status != null) {
                predicates = builder.and(predicates, builder.equal(root.get("status"), status));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + escapeLike(search.trim().toLowerCase(Locale.ROOT)) + "%";
                predicates = builder.and(predicates, builder.or(
                        builder.like(builder.lower(root.get("name")), pattern, '\\'),
                        builder.like(builder.lower(root.get("provider")), pattern, '\\')));
            }
            return predicates;
        };

        Page<SubscriptionResponse> result = subscriptionRepository.findAll(specification, pageable)
                .map(SubscriptionResponse::from);
        return SubscriptionPageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse get(UUID userId, UUID subscriptionId) {
        return SubscriptionResponse.from(findOwnedSubscription(userId, subscriptionId));
    }

    @Transactional
    public SubscriptionResponse create(UUID userId, SubscriptionRequest request) {
        validateRequest(request);
        User user = findUser(userId);
        Category category = findOwnedCategory(userId, request.categoryId());
        Subscription subscription = new Subscription(
                user,
                category,
                request.name().trim(),
                request.provider().trim(),
                request.amount(),
                normalizeCurrency(request.currency()),
                request.billingCycle());
        apply(subscription, request, category);
        return SubscriptionResponse.from(subscriptionRepository.save(subscription));
    }

    @Transactional
    public SubscriptionResponse update(UUID userId, UUID subscriptionId, SubscriptionRequest request) {
        validateRequest(request);
        Subscription subscription = findOwnedSubscription(userId, subscriptionId);
        if (freeTrialRepository.findBySubscription_IdAndUser_Id(subscriptionId, userId)
                .filter(trial -> trial.getStatus() == FreeTrialStatus.ACTIVE_TRIAL)
                .isPresent()
                && request.status() != SubscriptionStatus.PAUSED) {
            throw new SubscriptionConflictException(
                    "Use the linked trial actions to convert or cancel before changing subscription status.");
        }
        Category category = findOwnedCategory(userId, request.categoryId());
        subscription.setCategory(category);
        subscription.setName(request.name().trim());
        subscription.setProvider(request.provider().trim());
        subscription.setDescription(trimToNull(request.description()));
        subscription.setAmount(request.amount());
        subscription.setCurrency(normalizeCurrency(request.currency()));
        subscription.setBillingCycle(request.billingCycle());
        subscription.setStartedOn(request.startDate());
        subscription.setNextRenewalDate(request.nextBillingDate());
        subscription.setAutoRenewal(request.autoRenewal());
        subscription.setPaymentMethodDescription(trimToNull(request.paymentMethodDescription()));
        subscription.setCancellationUrl(trimToNull(request.cancellationUrl()));
        subscription.setNotes(trimToNull(request.notes()));
        subscription.setStatus(request.status());
        return SubscriptionResponse.from(subscription);
    }

    @Transactional
    public void delete(UUID userId, UUID subscriptionId) {
        Subscription subscription = findOwnedSubscription(userId, subscriptionId);
        if (freeTrialRepository.existsBySubscription_IdAndUser_Id(subscriptionId, userId)) {
            throw new SubscriptionConflictException(
                    "A subscription with a recorded free trial cannot be deleted.");
        }
        subscriptionRepository.delete(subscription);
    }

    @Transactional
    public void pauseForFreeTrial(UUID userId, UUID subscriptionId) {
        findOwnedSubscription(userId, subscriptionId).setStatus(SubscriptionStatus.PAUSED);
    }

    @Transactional
    public void convertFreeTrial(
            UUID userId,
            UUID subscriptionId,
            BigDecimal amount,
            LocalDate startedOn,
            LocalDate nextRenewalDate,
            boolean autoRenewal) {
        Subscription subscription = findOwnedSubscription(userId, subscriptionId);
        subscription.setAmount(amount);
        subscription.setStartedOn(startedOn);
        subscription.setNextRenewalDate(nextRenewalDate);
        subscription.setAutoRenewal(autoRenewal);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
    }

    @Transactional
    public void closeFreeTrial(UUID userId, UUID subscriptionId, SubscriptionStatus status) {
        if (status != SubscriptionStatus.CANCELLED && status != SubscriptionStatus.EXPIRED) {
            throw new IllegalArgumentException("A free trial can only close a subscription as cancelled or expired.");
        }
        Subscription subscription = findOwnedSubscription(userId, subscriptionId);
        subscription.setAutoRenewal(false);
        subscription.setStatus(status);
    }

    private void apply(Subscription subscription, SubscriptionRequest request, Category category) {
        subscription.setCategory(category);
        subscription.setDescription(trimToNull(request.description()));
        subscription.setStartedOn(request.startDate());
        subscription.setNextRenewalDate(request.nextBillingDate());
        subscription.setAutoRenewal(request.autoRenewal());
        subscription.setPaymentMethodDescription(trimToNull(request.paymentMethodDescription()));
        subscription.setCancellationUrl(trimToNull(request.cancellationUrl()));
        subscription.setNotes(trimToNull(request.notes()));
        subscription.setStatus(request.status());
    }

    private void validateRequest(SubscriptionRequest request) {
        LocalDate startDate = request.startDate();
        LocalDate nextBillingDate = request.nextBillingDate();
        if (startDate != null && nextBillingDate != null && nextBillingDate.isBefore(startDate)) {
            throw new InvalidSubscriptionException("Next billing date cannot be before the start date.");
        }
        normalizeCurrency(request.currency());
    }

    private String normalizeCurrency(String currency) {
        String code = currency.trim().toUpperCase(Locale.ROOT);
        try {
            Currency.getInstance(code);
        } catch (IllegalArgumentException exception) {
            throw new InvalidSubscriptionException("Currency must be a supported ISO 4217 code.");
        }
        return code;
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user no longer exists."));
    }

    private Category findOwnedCategory(UUID userId, UUID categoryId) {
        return categoryRepository.findByIdAndUser_Id(categoryId, userId)
                .orElseThrow(CategoryNotFoundException::new);
    }

    private Subscription findOwnedSubscription(UUID userId, UUID subscriptionId) {
        return subscriptionRepository.findByIdAndUser_Id(subscriptionId, userId)
                .orElseThrow(SubscriptionNotFoundException::new);
    }
}
