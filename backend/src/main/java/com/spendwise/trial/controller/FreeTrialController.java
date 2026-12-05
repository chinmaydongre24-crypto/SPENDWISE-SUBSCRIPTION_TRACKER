package com.spendwise.trial.controller;

import java.util.List;
import java.util.UUID;

import com.spendwise.auth.security.SpendWiseUserDetails;
import com.spendwise.trial.dto.FreeTrialRequest;
import com.spendwise.trial.dto.FreeTrialResponse;
import com.spendwise.trial.service.FreeTrialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trials")
public class FreeTrialController {

    private final FreeTrialService freeTrialService;

    public FreeTrialController(FreeTrialService freeTrialService) {
        this.freeTrialService = freeTrialService;
    }

    @GetMapping
    public List<FreeTrialResponse> list(@AuthenticationPrincipal SpendWiseUserDetails principal) {
        return freeTrialService.list(principal.getUserId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FreeTrialResponse create(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @Valid @RequestBody FreeTrialRequest request) {
        return freeTrialService.create(principal.getUserId(), request);
    }

    @PostMapping("/{id}/convert")
    public FreeTrialResponse convert(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @PathVariable UUID id) {
        return freeTrialService.convert(principal.getUserId(), id);
    }

    @PostMapping("/{id}/cancel")
    public FreeTrialResponse cancel(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @PathVariable UUID id) {
        return freeTrialService.cancel(principal.getUserId(), id);
    }
}
