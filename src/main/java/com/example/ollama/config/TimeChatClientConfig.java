package com.example.ollama.config;

import com.example.ollama.tools.TimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;


@Configuration
public class TimeChatClientConfig {

    @Bean("timeChatClient")
    public ChatClient chatClient(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService, TimeTools timeTools) {

        return chatClientBuilder
                .defaultTools(timeTools)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .memory(memory -> memory.eventFilter(
                                        EventFilter.lastN(20)))
                                .build())
                .build();
    }
}
