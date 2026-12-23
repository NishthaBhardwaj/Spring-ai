package com.example.ollama.config;

import com.example.ollama.advisors.ConversationLoggingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.session.SessionService;


@Configuration
public class ChatMemoryClientConfig {

    @Bean("ChatMemoryClientConfig")
    public ChatClient chatClient(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService) {

        return chatClientBuilder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .memory(memory -> memory.eventFilter(
                                                EventFilter.lastN(20)))
                                .build())
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }
}
