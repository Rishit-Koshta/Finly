package com.rishit.financetracker.ai.dto;

import java.time.Instant;

public record ChatConversationSummary(
        String conversationId,
        String lastMessage,
        Instant updatedAt,
        long totalMessages
) {}
