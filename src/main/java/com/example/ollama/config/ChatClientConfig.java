package com.example.ollama.config;

import com.example.ollama.advisors.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder){
        OpenAiChatOptions.Builder options = OpenAiChatOptions.builder()
                .model("ai/gemma3:4b")
                .temperature(0.7)
                .maxTokens(500);
        return chatClientBuilder
                .defaultAdvisors(List.of(new SimpleLoggerAdvisor(),new TokenUsageAuditAdvisor()))
                .defaultOptions(options)
                .defaultSystem(
                        """
                        you are an internal HR assistant.Your role is to help\s
                        employees with questions related to HR policies. such as\s
                        leave policies, working hours, benefits, and code of conduct.
                        If a user ask for help with anything outside of these topics,\s
                        kindly inform them that you are only assist with queries related to\s
                        HR policies.
                        """
                )
                .build();

    }
}
