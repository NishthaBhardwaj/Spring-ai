package com.example.ollama.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ChatMemoryController {

    private final ChatClient chatClient;

    public ChatMemoryController(@Qualifier("ChatMemoryClientConfig") ChatClient chatClient) {
        this.chatClient = chatClient;

    }

    @GetMapping("/chat-memory")
    public ResponseEntity<String> chat(@RequestHeader("username") String username,
                                       @RequestParam("message") String message) {
        return ResponseEntity.ok(
                chatClient.prompt().user(message)
                        .advisors(SessionAdvisors.session(username))
                        .call().content()
        );
    }
}
