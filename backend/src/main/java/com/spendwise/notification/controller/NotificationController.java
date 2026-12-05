package com.spendwise.notification.controller;

import java.util.List;
import java.util.UUID;

import com.spendwise.auth.security.SpendWiseUserDetails;
import com.spendwise.notification.dto.NotificationResponse;
import com.spendwise.notification.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> list(@AuthenticationPrincipal SpendWiseUserDetails principal) {
        return notificationService.list(principal.getUserId());
    }

    @PatchMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @PathVariable UUID id) {
        notificationService.markRead(principal.getUserId(), id);
    }

    @PostMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllRead(@AuthenticationPrincipal SpendWiseUserDetails principal) {
        notificationService.markAllRead(principal.getUserId());
    }
}
