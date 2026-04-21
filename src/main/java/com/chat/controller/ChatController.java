package com.chat.controller;

import com.chat.service.ChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public String chat(@RequestParam(required = false, defaultValue = "Act as a Travel Agent", name = "sysPrompt" ) 
    String sysPrompt, @RequestParam String message) {
        return chatService.askAI(sysPrompt, message);
    }
}