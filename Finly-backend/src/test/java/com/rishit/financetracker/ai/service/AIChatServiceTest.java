package com.rishit.financetracker.ai.service;

import com.rishit.financetracker.ai.entity.AIChatMessage;
import com.rishit.financetracker.ai.repository.AIChatMessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AIChatServiceTest {

    @Mock
    private AIChatMessageRepository messageRepository;

    @Mock
    private FinanceAIService financeAIService;

    @InjectMocks
    private AIChatService chatService;

    @Test
    void historyUsesTenMessagesPerPage() {
        AIChatMessage message = AIChatMessage.builder()
                .id("message-id")
                .userId("user-id")
                .conversationId("conversation-id")
                .role("USER")
                .content("How much did I spend?")
                .createdAt(Instant.now())
                .build();
        var page = new PageImpl<>(
                Collections.nCopies(5, message),
                PageRequest.of(2, 10),
                25
        );
        when(messageRepository.findByUserIdAndConversationId(
                eq("user-id"),
                eq("conversation-id"),
                any(Pageable.class)
        )).thenReturn(page);

        var response = chatService.getMessages("user-id", "conversation-id", 2);

        assertEquals(10, response.size());
        assertEquals(25, response.totalElements());
        assertEquals(3, response.totalPages());
        assertTrue(response.last());
        verify(messageRepository).findByUserIdAndConversationId(
                eq("user-id"),
                eq("conversation-id"),
                argThat((Pageable requestedPage) ->
                        requestedPage.getPageNumber() == 2 && requestedPage.getPageSize() == 10)
        );
    }

    @Test
    void latestHistoryIsDiscoveredFromMongoWithoutAStoredBrowserConversationId() {
        AIChatMessage latest = AIChatMessage.builder()
                .id("latest")
                .userId("user-id")
                .conversationId("mongo-conversation")
                .role("ASSISTANT")
                .content("Your latest answer")
                .createdAt(Instant.now())
                .build();
        when(messageRepository.findTopByUserIdOrderByCreatedAtDescIdDesc("user-id"))
                .thenReturn(Optional.of(latest));
        when(messageRepository.findByUserIdAndConversationId(
                eq("user-id"),
                eq("mongo-conversation"),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(
                Collections.singletonList(latest),
                PageRequest.of(0, 10),
                1
        ));

        var response = chatService.getLatestMessages("user-id", 0);

        assertEquals("mongo-conversation", response.conversationId());
        assertEquals("Your latest answer", response.messages().get(0).content());
    }
}
