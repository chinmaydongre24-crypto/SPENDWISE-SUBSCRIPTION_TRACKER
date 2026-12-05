package com.spendwise.assistant.controller;

import java.util.UUID;

import com.spendwise.assistant.dto.AssistantChatRequest;
import com.spendwise.assistant.dto.AssistantChatResponse;
import com.spendwise.assistant.dto.AssistantInsightsResponse;
import com.spendwise.assistant.service.FinancialAssistantService;
import com.spendwise.auth.security.SpendWiseUserDetails;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
public class FinancialAssistantController {

    private final FinancialAssistantService assistantService;

    public FinancialAssistantController(FinancialAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @GetMapping("/insights")
    public AssistantInsightsResponse insights(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @RequestParam(required = false) String currency) {
        return assistantService.insights(principal.getUserId(), currency);
    }

    @PostMapping("/chat")
    public AssistantChatResponse chat(
            @AuthenticationPrincipal SpendWiseUserDetails principal,
            @Valid @RequestBody AssistantChatRequest request) {
        return assistantService.chat(principal.getUserId(), request);
    }
}
