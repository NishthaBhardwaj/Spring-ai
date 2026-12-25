package com.example.ollama.controllers;

import com.example.ollama.advisors.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rag")
public class RagController {
    private final ChatClient chatClient;
    private final ChatClient webSearchClient;
    private final VectorStore vectorStore;

    @Value("classpath:/promptTemplate/systemPromptRandomDataTemplate.st")
    Resource promptTemplate;

    @Value("classpath:/promptTemplate/springAITeacher.st")
    Resource springAiTeacher;

    public RagController(@Qualifier("ChatMemoryClientConfig")ChatClient chatClient,
                         @Qualifier("webSearchRAGChatClient")ChatClient webSearchClient ,VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.webSearchClient = webSearchClient;
        this.vectorStore = vectorStore;
    }

    @GetMapping("/random/chat")
    public ResponseEntity<String> randomChat(@RequestHeader("username") String username,
                                       @RequestParam("message") String message) {
        /*SearchRequest searchRequest = SearchRequest.builder().query(message)
                .topK(3)
                .similarityThreshold(0.5).build();

        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);
        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));*/

        String answer = chatClient.prompt()
                .system(promptSystemSpec -> promptSystemSpec.text(promptTemplate))
                .advisors(SessionAdvisors.session(username))
                .user(message).call().content();

        return ResponseEntity.ok(answer);
    }

    @GetMapping("/document/chat")
    public ResponseEntity<String> documentChat(@RequestHeader("username") String username,
                                             @RequestParam("message") String message) {

        String answer = chatClient.prompt()
                .system(promptSystemSpec -> promptSystemSpec.text(springAiTeacher))
                .advisors(new TokenUsageAuditAdvisor())
                .advisors(SessionAdvisors.session(username))
                .user(message).call().content();

        return ResponseEntity.ok(answer);
    }

    @GetMapping("/web-search/chat")
    public ResponseEntity<String> webSearchChat(@RequestHeader("username") String username,
                                               @RequestParam("message") String message) {

        String answer = webSearchClient.prompt()
                .system(promptSystemSpec -> promptSystemSpec.text(springAiTeacher))
                .advisors(new TokenUsageAuditAdvisor())
                .advisors(SessionAdvisors.session(username))
                .user(message).call().content();

        return ResponseEntity.ok(answer);
    }

    @GetMapping("/language-test")
    public String languageTest(
            @RequestParam String message) {

        String response = chatClient.prompt()
                .user(message)
                .call()
                .content();


        System.out.println(response);
        return response;
    }
}
