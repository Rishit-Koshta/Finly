package com.rishit.financetracker.ai.dto;

import java.util.List;

public record ChatHistoryResponse(
        String conversationId,
        List<ChatMessageResponse> messages,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {}
