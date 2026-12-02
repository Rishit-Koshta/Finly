package com.rishit.financetracker.ai.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ai_chat_messages")
@CompoundIndex(
        name = "user_conversation_created_at",
        def = "{'userId': 1, 'conversationId': 1, 'createdAt': 1, '_id': 1}"
)
public class AIChatMessage {

    @Id
    private String id;

    private String userId;

    private String conversationId;

    private String role;

    private String content;

    private Instant createdAt;
}
