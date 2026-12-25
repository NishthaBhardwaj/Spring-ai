package com.example.ollama.config;

import com.example.ollama.advisors.TokenUsageAuditAdvisor;
import com.example.ollama.rag.WebSearchDocumentRetriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.List;

@Configuration
public class WebSearchRAGChatClientConfig {

    @Bean("webSearchRAGChatClient")
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder,
                                 SessionService sessionService, RestClient.Builder restClientBuilder
    ) {

        List<Advisor> advisors = SessionAdvisors.builder(sessionService)
                .memory(event -> event.eventFilter(EventFilter.lastN(5))).build();
        var SessionAdvisors = RetrievalAugmentationAdvisor.builder().documentRetriever(WebSearchDocumentRetriever.builder()
                .restClientBuilder(restClientBuilder).maxResults(5).build()).build();
        return chatClientBuilder.defaultAdvisors(SessionAdvisors)
                .defaultAdvisors(advisors).build();

    }
}
