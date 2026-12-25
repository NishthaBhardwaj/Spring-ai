package com.example.ollama.config;

import io.qdrant.client.QdrantClient;
import org.springframework.ai.chat.cache.semantic.SemanticCache;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.ai.vectorstore.redis.cache.semantic.DefaultSemanticCache;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.RedisClient;

@Configuration
public class SemanticCacheConfig {

    /*@Bean
    RedisClient redisClient(
            @Value("${spring.data.redis.host:localhost}")
            String host,
            @Value("${spring.data.redis.port:6379}")
            int port) {
        System.out.println("Connecting to Redis: " + host + ":" + port);
        RedisClient client = RedisClient.builder()
                .hostAndPort(host, port)
                .build();

        System.out.println("Redis response: " + client.ping());

        return client;
    }*/

    @Bean("cacheVectorStore")
    VectorStore cacheVectorStore(QdrantClient qdrantClient, EmbeddingModel embeddingModel){
        return QdrantVectorStore.builder(qdrantClient, embeddingModel)
                .collectionName("semantic-cache")
                .initializeSchema(true).build();

    }

    /*@Bean
    public SemanticCache semanticCache(RedisClient redisClient, EmbeddingModel embeddingModel){
        return DefaultSemanticCache.builder()
                .jedisClient(redisClient)
                .embeddingModel(embeddingModel)
                .similarityThreshold(0.9)
                .indexName("semantic-cache")
                .prefix("cache")
                .build();

    }*/

    @Bean("semanticCache")
    public SemanticCache semanticCache(@Qualifier("cacheVectorStore") VectorStore vectorStore, EmbeddingModel embeddingModel){
        return DefaultSemanticCache.builder()
                .vectorStore(vectorStore)
                .embeddingModel(embeddingModel)
                .similarityThreshold(0.95)
                .build();

    }

    @Bean
    public SemanticCacheAdvisor semanticCacheAdvisor(SemanticCache semanticCache){
        return SemanticCacheAdvisor.builder()
                .cache(semanticCache)
                .scopeResolver(request -> "global")
                .build();
    }
}
