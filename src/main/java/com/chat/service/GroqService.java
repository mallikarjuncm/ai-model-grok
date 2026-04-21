package com.chat.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GroqService {

    private final WebClient webClient;

    @Value("${GROQ_MODEL}")
    private String model;
  
    public GroqService(WebClient webClient) {
        this.webClient = webClient;
    }

    @SuppressWarnings("unchecked")
    public String askAI(String systemPrompt, String userMessage) {
        if(model == null){
            System.out.println("model is null");
        }
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userMessage)
                )
        );
        return webClient.post()
                .uri("/chat/completions")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    List<Map<String, Object>> choices =
                            (List<Map<String, Object>>) response.get("choices");

                    Map<String, Object> message =
                            (Map<String, Object>) choices.get(0).get("message");

                    return message.get("content").toString();
                })
                .block();
    }
}