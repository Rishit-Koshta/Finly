package com.rishit.financetracker.ai.service;

import com.rishit.financetracker.ai.entity.AIChatMessage;
import com.rishit.financetracker.ai.rag.RAGService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FinanceAIService {

    private final ChatClient chatClient;
    private final RAGService ragService;
    private final FinancialContextService contextService;

    public FinanceAIService(
            ChatClient groqChatClient,
            RAGService ragService,
            FinancialContextService contextService
    ) {
        this.chatClient = groqChatClient;
        this.ragService = ragService;
        this.contextService = contextService;
    }

    public String askFinanceAI(String userId, String question) {
        return generateAnswer(userId, question, List.of());
    }

    public String generateAnswer(String userId, String question, List<AIChatMessage> history) {
        String financialContext = contextService.buildContext(userId);
        String knowledge = ragService.retrieve(question);
        String instructions = """
                You are Finly, a personal finance assistant.
                Use the provided account data and retrieved finance references as context.
                Do not invent account activity, balances, or budgets. Clearly say when data is missing.
                Provide concise, practical answers. Use INR (₹) when discussing rupees.
                Account data:
                %s

                Retrieved finance references:
                %s
                """.formatted(financialContext, knowledge);

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(instructions));
        for (AIChatMessage message : history) {
            if ("USER".equals(message.getRole())) {
                messages.add(new UserMessage(message.getContent()));
            } else if ("ASSISTANT".equals(message.getRole())) {
                messages.add(new AssistantMessage(message.getContent()));
            }
        }
        messages.add(new UserMessage(question));

        String answer = chatClient.prompt()
                .messages(messages)
                .call()
                .content();
        if (answer == null || answer.isBlank()) {
            throw new IllegalStateException("The AI provider returned an empty response");
        }
        return answer;
    }
}
