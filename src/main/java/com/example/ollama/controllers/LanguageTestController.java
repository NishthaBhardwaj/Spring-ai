package com.example.ollama.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class LanguageTestController {

    private final ChatClient plainChatClient;

    public LanguageTestController(
            @Qualifier("plainChatClient") ChatClient plainChatClient) {
        this.plainChatClient = plainChatClient;
    }

    @GetMapping("/language")
    public String test(@RequestParam String message) {

        return plainChatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
