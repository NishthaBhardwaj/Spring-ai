package com.example.ollama.controllers;

import com.example.ollama.service.HelpDeskTicketService;
import com.example.ollama.tools.HelpDeskTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tools")
public class HelpDeskController {
    private final ChatClient chatClient;
    private final HelpDeskTools tools;

    public HelpDeskController(@Qualifier("helpDeskChatClient") ChatClient chatClient,
                              HelpDeskTools tools) {
        this.chatClient = chatClient;
        this.tools = tools;
    }

    @GetMapping("/help-desk")
    public ResponseEntity<String> locatTime(@RequestHeader("username") String username,
                                            @RequestParam("message") String message) {
        return ResponseEntity.ok(chatClient
                .prompt()
                .advisors(SessionAdvisors.session(username))
                .user(message)
                .tools(tools)
                .toolContext(Map.of("username", username))
                .call().content());
    }
}
