package com.spendwise.assistant.dto;

public record AssistantChatResponse(
        String answer,
        String source,
        String currency) {
}
