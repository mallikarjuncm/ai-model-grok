package com.chat.controller;

import com.chat.service.GroqService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    //private final ChatService chatService;
    private final GroqService groqService;


    public ChatController(GroqService groqService) {
        this.groqService = groqService;
    }

    @GetMapping
    public String chat(@RequestParam String message) {
        return groqService.chat(message);
    }
}