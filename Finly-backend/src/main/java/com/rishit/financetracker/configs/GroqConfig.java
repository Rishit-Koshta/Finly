package com.rishit.financetracker.configs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GroqConfig {

    @Bean
    public OpenAiChatModel groqChatModel(
            @Value("${groq.api.key:}") String apiKey,
            @Value("${groq.ai.base.url:https://api.groq.com/openai/v1}") String baseUrl,
            @Value("${groq.model:openai/gpt-oss-20b}") String model
    ) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .model(model)
                .build();

        return OpenAiChatModel.builder()
                .options(options)
                .build();
    }

    @Bean
    public ChatClient groqChatClient(OpenAiChatModel groqChatModel) {
        return ChatClient.builder(groqChatModel).build();
    }

}