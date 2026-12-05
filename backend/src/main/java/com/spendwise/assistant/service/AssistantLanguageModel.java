package com.spendwise.assistant.service;

import java.util.Optional;
import java.util.List;

public interface AssistantLanguageModel {

    boolean isAvailable();

    Optional<String> answer(String question, String financialContext, List<ChatTurn> history);

    record ChatTurn(String role, String content) {
    }
}
