package com.chat.controller;

import com.chat.service.GroqService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final GroqService groqService;

    public ChatController(GroqService groqService) {
        this.groqService = groqService;
    }

    @GetMapping
    public String chat(@RequestParam(required = false, defaultValue = "Act as a Travel Agent", name = "sysPrompt" ) 
    String sysPrompt, @RequestParam String message) {
        return groqService.askAI(sysPrompt, message);
    }
}
//   Controller → Service → WebClient → Groq API