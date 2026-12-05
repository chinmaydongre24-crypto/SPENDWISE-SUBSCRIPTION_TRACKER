package com.spendwise.subscription.controller;

import java.util.UUID;

import com.spendwise.auth.security.SpendWiseUserDetails;
import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.subscription.dto.SubscriptionPageResponse;
import com.spendwise.subscription.dto.SubscriptionRequest;
import com.spendwise.subscription.dto.SubscriptionResponse;
import com.spendwise.subscription.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    public SubscriptionPageResponse list(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) SubscriptionStatus status,
            @RequestParam(defaultValue = "nextBillingDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        return subscriptionService.list(
                principal.getUserId(), search, categoryId, status, sortBy, direction, page, size);
    }

    @GetMapping("/{id}")
    public SubscriptionResponse get(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @PathVariable UUID id) {
        return subscriptionService.get(principal.getUserId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse create(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @Valid @RequestBody SubscriptionRequest request) {
        return subscriptionService.create(principal.getUserId(), request);
    }

    @PutMapping("/{id}")
    public SubscriptionResponse update(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @PathVariable UUID id,
            @Valid @RequestBody SubscriptionRequest request) {
        return subscriptionService.update(principal.getUserId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @PathVariable UUID id) {
        subscriptionService.delete(principal.getUserId(), id);
    }
}
