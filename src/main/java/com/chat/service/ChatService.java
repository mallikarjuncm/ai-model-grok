package com.chat.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String askAI(String sysPrompt, String message) {

        return chatClient.prompt()
                .system(sysPrompt)   // ✅ works perfectly in Gemini
                .user(message)
                .call()
                .content();
    }
}