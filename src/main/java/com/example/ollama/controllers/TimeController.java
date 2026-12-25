package com.example.ollama.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/tools")
public class TimeController {

    private final ChatClient chatClient;

    public TimeController(@Qualifier("timeChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/local-time")
    public ResponseEntity<String> locatTime(@RequestHeader("username") String username,
                                            @RequestParam("message") String message) {
        return ResponseEntity.ok(chatClient
                .prompt()
                .advisors(SessionAdvisors.session(username))
                .user(message)
                .call().content());
    }
}
