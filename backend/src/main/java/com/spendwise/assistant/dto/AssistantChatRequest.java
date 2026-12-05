package com.spendwise.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;

public record AssistantChatRequest(
        @NotBlank @Size(max = 1000) String question,
        @Pattern(regexp = "^[A-Z]{3}$") String currency,
        @Size(max = 8) java.util.List<@Valid HistoryMessage> history) {

    public record HistoryMessage(
            @jakarta.validation.constraints.NotNull Role role,
            @NotBlank @Size(max = 1000) String content) {
    }

    public enum Role {
        USER,
        ASSISTANT
    }
}
