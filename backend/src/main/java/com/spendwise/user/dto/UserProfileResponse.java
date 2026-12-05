package com.spendwise.user.dto;

import java.time.Instant;
import java.util.UUID;

import com.spendwise.user.entity.User;

public record UserProfileResponse(
        UUID id,
        String email,
        String fullName,
        String defaultCurrency,
        String timezone,
        Instant createdAt,
        Instant updatedAt) {

    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getDefaultCurrency(),
                user.getTimezone(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}
