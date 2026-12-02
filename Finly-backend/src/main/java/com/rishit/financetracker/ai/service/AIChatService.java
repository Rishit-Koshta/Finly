package com.rishit.financetracker.ai.service;

import com.rishit.financetracker.ai.dto.ChatHistoryResponse;
import com.rishit.financetracker.ai.dto.ChatConversationSummary;
import com.rishit.financetracker.ai.dto.ChatMessageResponse;
import com.rishit.financetracker.ai.dto.ChatResponse;
import com.rishit.financetracker.ai.entity.AIChatMessage;
import com.rishit.financetracker.ai.repository.AIChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AIChatService {

    private static final int PAGE_SIZE = 10;

    private final AIChatMessageRepository messageRepository;
    private final FinanceAIService financeAIService;

    public ChatResponse sendMessage(String userId, String conversationId, String content) {
        String resolvedConversationId = conversationId == null || conversationId.isBlank()
                ? UUID.randomUUID().toString()
                : conversationId;

        List<AIChatMessage> history = messageRepository
                .findTop10ByUserIdAndConversationIdOrderByCreatedAtDescIdDesc(
                        userId,
                        resolvedConversationId
                );
        Collections.reverse(history);

        String answer = financeAIService.generateAnswer(userId, content.trim(), history);
        messageRepository.save(AIChatMessage.builder()
                .userId(userId)
                .conversationId(resolvedConversationId)
                .role("USER")
                .content(content.trim())
                .createdAt(Instant.now())
                .build());
        messageRepository.save(AIChatMessage.builder()
                .userId(userId)
                .conversationId(resolvedConversationId)
                .role("ASSISTANT")
                .content(answer)
                .createdAt(Instant.now())
                .build());

        long totalMessages = messageRepository.countByUserIdAndConversationId(
                userId,
                resolvedConversationId
        );
        return new ChatResponse(resolvedConversationId, answer, totalMessages);
    }

    public ChatHistoryResponse getMessages(String userId, String conversationId, int pageNumber) {
        Page<AIChatMessage> messagePage = messageRepository.findByUserIdAndConversationId(
                userId,
                conversationId,
                PageRequest.of(
                        pageNumber,
                        PAGE_SIZE,
                        Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id"))
                )
        );

        List<ChatMessageResponse> messages = messagePage.getContent().stream()
                .map(message -> new ChatMessageResponse(
                        message.getId(),
                        message.getRole(),
                        message.getContent(),
                        message.getCreatedAt()
                ))
                .toList();

        return new ChatHistoryResponse(
                conversationId,
                messages,
                messagePage.getNumber(),
                PAGE_SIZE,
                messagePage.getTotalElements(),
                messagePage.getTotalPages(),
                messagePage.isLast()
        );
    }

    public ChatHistoryResponse getLatestMessages(String userId, int pageNumber) {
        return messageRepository.findTopByUserIdOrderByCreatedAtDescIdDesc(userId)
                .map(latestMessage -> getMessages(
                        userId,
                        latestMessage.getConversationId(),
                        pageNumber
                ))
                .orElseGet(() -> new ChatHistoryResponse(
                        null,
                        List.of(),
                        0,
                        PAGE_SIZE,
                        0,
                        0,
                        true
                ));
    }

    public List<ChatConversationSummary> getConversations(String userId) {
        return messageRepository.findConversationSummariesByUserId(userId);
    }
}
