package com.ai.crud.config;

import com.ai.crud.rag.PersistentVectorStore;
import com.ai.crud.service.OllamaClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(CrudGeneratorProperties.class)
public class OllamaConfig {

    @Bean
    public RestClient restClient(CrudGeneratorProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(8));
        return RestClient.builder()
                .baseUrl(properties.getOllama().getBaseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    @Bean
    public ChatLanguageModel codingModel(CrudGeneratorProperties properties) {
        return OllamaChatModel.builder()
                .baseUrl(properties.getOllama().getBaseUrl())
                .modelName(properties.getOllama().getChatModel())
                .temperature(0.2)
                .timeout(Duration.ofSeconds(properties.getOllama().getTimeoutSeconds()))
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel(CrudGeneratorProperties properties) {
        return OllamaEmbeddingModel.builder()
                .baseUrl(properties.getOllama().getBaseUrl())
                .modelName(properties.getOllama().getEmbeddingModel())
                .build();
    }

    @Bean
    public EmbeddingStore<TextSegment> langChainEmbeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    @Bean
    public OllamaClient ollamaClient(RestClient restClient, CrudGeneratorProperties properties) {
        return new OllamaClient(restClient, properties);
    }

    @Bean
    public PersistentVectorStore persistentVectorStore(CrudGeneratorProperties properties, ObjectMapper objectMapper) {
        return new PersistentVectorStore(properties.getVectorStoreFile(), objectMapper);
    }
}
