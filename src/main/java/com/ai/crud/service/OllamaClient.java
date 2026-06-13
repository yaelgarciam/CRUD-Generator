package com.ai.crud.service;

import com.ai.crud.config.CrudGeneratorProperties;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OllamaClient {

    private final RestClient restClient;
    private final CrudGeneratorProperties properties;

    public OllamaClient(RestClient restClient, CrudGeneratorProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    public Optional<String> generate(String prompt) {
        try {
            Map<String, Object> body = Map.of(
                    "model", properties.getOllama().getChatModel(),
                    "prompt", prompt,
                    "stream", false,
                    "options", Map.of("temperature", 0.2)
            );

            Map<?, ?> response = restClient.post()
                    .uri("/api/generate")
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response == null || response.get("response") == null) {
                return Optional.empty();
            }
            return Optional.of(response.get("response").toString());
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }

    public Optional<List<Double>> embed(String text) {
        try {
            Map<String, Object> body = Map.of(
                    "model", properties.getOllama().getEmbeddingModel(),
                    "prompt", text
            );

            Map<?, ?> response = restClient.post()
                    .uri("/api/embeddings")
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            Object embedding = response == null ? null : response.get("embedding");
            if (!(embedding instanceof List<?> values)) {
                return Optional.empty();
            }

            return Optional.of(values.stream()
                    .filter(Number.class::isInstance)
                    .map(Number.class::cast)
                    .map(Number::doubleValue)
                    .toList());
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }
}
