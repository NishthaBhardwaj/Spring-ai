
package com.example.ollama.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.http.MediaType;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

public class WebSearchDocumentRetriever implements DocumentRetriever {

    private static final Logger logger =
            LoggerFactory.getLogger(WebSearchDocumentRetriever.class);

    private static final String FIRECRAWL_BASE_URL =
            "https://api.firecrawl.dev/v2";

    private static final int DEFAULT_RESULT_LIMIT = 3;

    private final int resultLimit;
    private final RestClient restClient;

    public WebSearchDocumentRetriever(
            RestClient.Builder clientBuilder,
            int resultLimit) {

        Assert.notNull(clientBuilder,
                "clientBuilder cannot be null");

        if (resultLimit <= 0) {
            throw new IllegalArgumentException(
                    "resultLimit must be greater than 0");
        }

        this.restClient = clientBuilder
                .baseUrl(FIRECRAWL_BASE_URL)
                .build();

        this.resultLimit = resultLimit;
    }

    @Override
    public List<Document> retrieve(Query query) {

        Assert.notNull(query, "query cannot be null");

        String q = query.text();

        Assert.hasText(q, "query.text() cannot be empty");

        long startTime = System.currentTimeMillis();

        logger.info("Searching Firecrawl: {}", q);

        try {

            FirecrawlResponsePayload response =
                    restClient.post()
                            .uri("/search")
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(new FirecrawlRequestPayload(
                                    q,
                                    resultLimit
                            ))
                            .retrieve()
                            .body(FirecrawlResponsePayload.class);

            if (response == null || !response.success()
                    || response.data() == null
                    || CollectionUtils.isEmpty(
                    response.data().web())) {

                logger.warn("No Firecrawl search results found");

                return List.of();
            }

            List<Document> documents = new ArrayList<>();

            for (FirecrawlResponsePayload.Hit hit :
                    response.data().web()) {

                String content = hit.description();

                if (content == null || content.isBlank()) {
                    continue;
                }

                Document document = Document.builder()
                        .text(content)
                        .metadata("title", hit.title())
                        .metadata("url", hit.url())
                        .metadata("source", "firecrawl")
                        .build();

                documents.add(document);
            }

            logger.info(
                    "Firecrawl returned {} documents in {} ms",
                    documents.size(),
                    System.currentTimeMillis() - startTime
            );

            return documents;

        } catch (Exception e) {

            logger.error("Firecrawl search failed: {}", e.getMessage());

            throw new RuntimeException(
                    "Error retrieving documents from Firecrawl", e);
        }
    }

    record FirecrawlRequestPayload(
            String query,
            int limit) {
    }

    record FirecrawlResponsePayload(
            boolean success,
            Data data) {

        record Data(List<Hit> web) {
        }

        record Hit(
                String title,
                String url,
                String description) {
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private RestClient.Builder clientBuilder;

        private int resultLimit = DEFAULT_RESULT_LIMIT;

        private Builder() {
        }

        public Builder restClientBuilder(
                RestClient.Builder clientBuilder) {

            this.clientBuilder = clientBuilder;
            return this;
        }

        public Builder maxResults(int maxResults) {

            if (maxResults <= 0) {
                throw new IllegalArgumentException(
                        "maxResults must be greater than 0");
            }

            this.resultLimit = maxResults;

            return this;
        }

        public WebSearchDocumentRetriever build() {

            return new WebSearchDocumentRetriever(
                    clientBuilder,
                    resultLimit);
        }
    }
}
