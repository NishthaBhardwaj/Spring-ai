package com.example.ollama.advisors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;

@Slf4j
public class ConversationLoggingAdvisor implements CallAdvisor {

    @Override
    public ChatClientResponse adviseCall(
            ChatClientRequest request,
            CallAdvisorChain chain) {

        log.info("========== COMPLETE PROMPT ==========");

        request.prompt().getInstructions().forEach(message -> {
            log.info("ROLE: {}", message.getMessageType());
            log.info("CONTENT: {}", message.getText());
        });

        log.info("=====================================");

        return chain.nextCall(request);
    }

    @Override
    public String getName() {
        return "ConversationLoggingAdvisor";
    }

    @Override
    public int getOrder() {
        return 1100;
    }
}