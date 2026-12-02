package com.rishit.financetracker.ai.repository;

import com.rishit.financetracker.ai.dto.ChatConversationSummary;
import com.rishit.financetracker.ai.entity.AIChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AIChatMessageRepository extends MongoRepository<AIChatMessage, String> {

    Page<AIChatMessage> findByUserIdAndConversationId(
            String userId,
            String conversationId,
            Pageable pageable
    );

    List<AIChatMessage> findTop10ByUserIdAndConversationIdOrderByCreatedAtDescIdDesc(
            String userId,
            String conversationId
    );

    long countByUserIdAndConversationId(String userId, String conversationId);

    Optional<AIChatMessage> findTopByUserIdOrderByCreatedAtDescIdDesc(String userId);

    @Aggregation(pipeline = {
            "{ $match: { userId: ?0 } }",
            "{ $sort: { createdAt: -1, _id: -1 } }",
            "{ $group: { _id: \"$conversationId\", lastMessage: { $first: \"$content\" }, updatedAt: { $first: \"$createdAt\" }, totalMessages: { $sum: 1 } } }",
            "{ $project: { _id: 0, conversationId: \"$_id\", lastMessage: 1, updatedAt: 1, totalMessages: 1 } }",
            "{ $sort: { updatedAt: -1 } }"
    })
    List<ChatConversationSummary> findConversationSummariesByUserId(String userId);
}
