package com.rishit.financetracker.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @Size(max = 64) String conversationId,
        @NotBlank @Size(max = 4000) String message
) {}
