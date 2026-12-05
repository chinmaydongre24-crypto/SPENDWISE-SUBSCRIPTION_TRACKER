package com.spendwise.analytics.service;

import java.util.UUID;

import com.spendwise.analytics.dto.AnalyticsResponse;
import com.spendwise.dashboard.service.DashboardService;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

    private final DashboardService dashboardService;

    public AnalyticsService(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    public AnalyticsResponse getAnalytics(UUID userId) {
        return dashboardService.getAnalytics(userId);
    }
}
