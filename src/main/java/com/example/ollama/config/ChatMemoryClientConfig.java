package com.example.ollama.config;

import com.example.ollama.advisors.ConversationLoggingAdvisor;
import com.example.ollama.rag.PIIMaskingDocumentPostProcessor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.session.SessionService;

import java.util.List;


@Configuration
public class ChatMemoryClientConfig {

    @Bean("ChatMemoryClientConfig")
    public ChatClient chatClient(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService,
            RetrievalAugmentationAdvisor retrievalAugmentationAdvisor) {

        return chatClientBuilder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .memory(memory -> memory.eventFilter(
                                                EventFilter.lastN(20)))
                                .build())
                .defaultAdvisors(List.of(new SimpleLoggerAdvisor(), retrievalAugmentationAdvisor))
                .build();
    }

    @Bean
    RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(VectorStore vectorStore,
                                                              ChatClient.Builder chatClientBuilder){
        return RetrievalAugmentationAdvisor.builder()
                .queryTransformers(
                        TranslationQueryTransformer.builder().chatClientBuilder(chatClientBuilder.clone())
                                .targetLanguage("english")
                                .build()
                )
                .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore)
                        .topK(5).similarityThreshold(0.5).build())
                .documentPostProcessors(PIIMaskingDocumentPostProcessor.builder())

                .build();

    }

    @Bean("plainChatClient")
    public ChatClient plainChatClient(
            ChatClient.Builder builder) {

        return builder
                .defaultSystem("""
                You are a helpful multilingual assistant.

                Always respond in the same language as the user's
                latest message.

                Never switch languages unexpectedly.
                """)
                .build();
    }
}
