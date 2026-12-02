package com.rishit.financetracker.ai.dto;

public record ChatResponse(
        String conversationId,
        String answer,
        long totalMessages
) {}
