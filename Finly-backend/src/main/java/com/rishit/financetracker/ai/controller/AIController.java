package com.rishit.financetracker.ai.controller;

import com.rishit.financetracker.ai.dto.AIRequest;
import com.rishit.financetracker.ai.dto.AIResponse;
import com.rishit.financetracker.ai.dto.ChatHistoryResponse;
import com.rishit.financetracker.ai.dto.ChatConversationSummary;
import com.rishit.financetracker.ai.dto.ChatRequest;
import com.rishit.financetracker.ai.dto.ChatResponse;
import com.rishit.financetracker.ai.service.AIChatService;
import com.rishit.financetracker.ai.service.FinanceAIService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Validated
public class AIController {

    private final FinanceAIService aiService;
    private final AIChatService chatService;

    @PostMapping("/ask")
    public AIResponse ask(
            @Valid @RequestBody AIRequest request,
            @RequestAttribute("userId") String userId
    ) {

        String answer = aiService.askFinanceAI(
                userId,
                request.getQuestion()
        );

        return new AIResponse(answer);
    }

    @PostMapping("/chat")
    public ChatResponse chat(
            @Valid @RequestBody ChatRequest request,
            @RequestAttribute("userId") String userId
    ) {
        return chatService.sendMessage(userId, request.conversationId(), request.message());
    }

    @GetMapping("/chat/{conversationId}/messages")
    public ChatHistoryResponse getMessages(
            @PathVariable String conversationId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestAttribute("userId") String userId
    ) {
        return chatService.getMessages(userId, conversationId, page);
    }

    @GetMapping("/chat/latest")
    public ChatHistoryResponse getLatestMessages(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestAttribute("userId") String userId
    ) {
        return chatService.getLatestMessages(userId, page);
    }

    @GetMapping("/chat/conversations")
    public List<ChatConversationSummary> getConversations(
            @RequestAttribute("userId") String userId
    ) {
        return chatService.getConversations(userId);
    }
}