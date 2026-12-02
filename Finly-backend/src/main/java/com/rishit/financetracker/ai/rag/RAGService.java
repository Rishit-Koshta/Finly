package com.rishit.financetracker.ai.rag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;

@Service
public class RAGService {

    private final WebClient webClient;

    public RAGService(
            WebClient.Builder webClientBuilder,
            @Value("${ai.retrieval.base-url:http://localhost:8000}") String baseUrl
    ) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    public String retrieve(String query) {
        try {
            RetrievalResponse response = webClient.post()
                    .uri("/retrieve")
                    .bodyValue(new RetrievalRequest(query, 3))
                    .retrieve()
                    .bodyToMono(RetrievalResponse.class)
                    .block(Duration.ofSeconds(10));

            if (response == null || response.documents() == null) {
                throw new IllegalStateException("TF-IDF retrieval service returned an empty response");
            }

            return response.documents().stream()
                    .map(RetrievedDocument::content)
                    .reduce((first, second) -> first + "\n" + second)
                    .orElse("No related finance knowledge was found.");
        } catch (WebClientRequestException | WebClientResponseException exception) {
            throw new IllegalStateException("TF-IDF retrieval service is unavailable", exception);
        }
    }

    private record RetrievalRequest(String query, int topK) {}

    private record RetrievalResponse(List<RetrievedDocument> documents) {}

    private record RetrievedDocument(String id, String content, double score) {}
}