package com.spendwise.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank @Size(max = 200) String fullName,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{3}$") String defaultCurrency,
        @NotBlank @Size(max = 64) String timezone) {
}
