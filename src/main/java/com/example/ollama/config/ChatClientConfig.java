package com.example.ollama.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder){
        return chatClientBuilder
                .defaultAdvisors(new SimpleLoggerAdvisor())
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
