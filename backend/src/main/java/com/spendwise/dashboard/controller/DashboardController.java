package com.spendwise.dashboard.controller;

import com.spendwise.auth.security.SpendWiseUserDetails;
import com.spendwise.dashboard.dto.DashboardResponse;
import com.spendwise.dashboard.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse getDashboard(@AuthenticationPrincipal SpendWiseUserDetails principal) {
        return dashboardService.getDashboard(principal.getUserId());
    }
}
