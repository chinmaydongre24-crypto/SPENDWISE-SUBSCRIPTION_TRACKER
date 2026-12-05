package com.spendwise.analytics.controller;

import com.spendwise.analytics.dto.AnalyticsResponse;
import com.spendwise.analytics.service.AnalyticsService;
import com.spendwise.auth.security.SpendWiseUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public AnalyticsResponse getAnalytics(@AuthenticationPrincipal SpendWiseUserDetails principal) {
        return analyticsService.getAnalytics(principal.getUserId());
    }
}
