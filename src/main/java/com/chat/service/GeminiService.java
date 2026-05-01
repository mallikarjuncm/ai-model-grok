package com.chat.service;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;

@Service
@Slf4j
public class GeminiService {

    Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final WebClient webClient;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.url}")
    private String apiUrl;

    public GeminiService(WebClient webClient) {
        this.webClient = webClient;
    }

    public String getResponse(String prompt) {

        String url = apiUrl + "?key=" + apiKey;

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        try {
            return webClient.post()
                    .uri(url)
                    .bodyValue(requestBody)
                    .retrieve()

                    // 🔴 Handle HTTP errors
                    .onStatus(status -> status.is4xxClientError(), response -> {
                        log.error("Client Error: {}", response.statusCode());
                        return Mono.error(new RuntimeException("Client Error"));
                    })
                    .onStatus(status -> status.is5xxServerError(), response -> {
                        log.error("Server Error: {}", response.statusCode());
                        return Mono.error(new RuntimeException("Server Error"));
                    })

                    .bodyToMono(Map.class)

                    // ⏱ Timeout fallback
                    .timeout(java.time.Duration.ofSeconds(10))

                    .map(this::extractText)

                    // 🛑 Graceful fallback
                    .onErrorResume(ex -> {
                        log.error("Error calling Gemini API: {}", ex.getMessage());
                        return Mono.just("AI service temporarily unavailable. Please try again.");
                    })

                    .block(); // blocking for simplicity (can make reactive later)

        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage());
            return "Unexpected error occurred";
        }
    }

        private String extractText(Map  response) {
        try {
            List candidates = (List) response.get("candidates");
            Map first = (Map) candidates.get(0);
            Map content = (Map) first.get("content");
            List parts = (List) content.get("parts");
            Map textPart = (Map) parts.get(0);

            String result = textPart.get("text").toString();

            // ✅ Log response
            log.info("Gemini Response: {}", result);
            
          
            return result;

        } catch (Exception e) {
            log.error("Error parsing response: {}", e.getMessage());
            return "Error parsing AI response";
        }
    }
}