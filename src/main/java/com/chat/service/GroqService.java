package com.chat.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GroqService {

    private final WebClient webClient;

    public GroqService(WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl("https://api.groq.com/openai/v1")
                .build();
    }

    public String chat(String prompt) {

    String apiKey = System.getenv("GROQ_API_KEY");

    if (apiKey == null) {
        throw new RuntimeException("API Key not set");
    }

    Map<String, Object> request = Map.of(
            "model", "llama-3.1-8b-instant",
            "messages", List.of(Map.of("role", "user", "content", prompt))
    ); 

      return webClient.post()
            .uri("/chat/completions")
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .bodyValue(request)
            .retrieve()
            .onStatus(status -> status.isError(), response ->
                    response.bodyToMono(String.class)
                            .map(err -> new RuntimeException("Groq Error: " + err))
            )
            .bodyToMono(Map.class)
            .map(res -> {
                List choices = (List) res.get("choices");
                Map first = (Map) choices.get(0);
                Map message = (Map) first.get("message");
                return message.get("content").toString();
            })
            .block();
}
}