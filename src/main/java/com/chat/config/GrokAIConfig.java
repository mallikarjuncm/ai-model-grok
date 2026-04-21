package com.chat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class GrokAIConfig {

   @Value("${GROQ_BASE_URL}")
    private String baseUrl;

    @Value("${GROQ_API_KEY}")
    private String apiKey;

    @Bean
    public WebClient webClient() {

        if(baseUrl == null || apiKey == null){
            System.out.println("Base URL or API Key is null");
        }
        
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
  
}

