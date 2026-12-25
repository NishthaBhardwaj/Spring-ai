package com.example.ollama.config;

import com.example.ollama.tools.TimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.execution.DefaultToolExecutionExceptionProcessor;
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.List;


@Configuration
public class HelpDeskChatClientConfig {

    @Value("classpath:/promptTemplate/helpDeskSystemPromptTemplate.st")
    Resource promptTemplate;

    @Bean("helpDeskChatClient")
    public ChatClient chatClient(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService, TimeTools timeTools) {

        return chatClientBuilder
                .defaultSystem(promptTemplate)
                .defaultTools(timeTools)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .memory(memory -> memory.eventFilter(
                                        EventFilter.lastN(20)))
                                .build())
                .build();
    }

    @Bean
    ToolExecutionExceptionProcessor toolExecutionExceptionProcessor(){
        return new DefaultToolExecutionExceptionProcessor(false);
    }
}
