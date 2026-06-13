package com.ai.crud.rag;

import com.ai.crud.service.OllamaClient;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class DocumentIngester {

    private final OllamaClient ollamaClient;
    private final PersistentVectorStore store;

    public DocumentIngester(OllamaClient ollamaClient, PersistentVectorStore store) {
        this.ollamaClient = ollamaClient;
        this.store = store;
    }

    @PostConstruct
    public void ingest() throws IOException {
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath:/knowledge-base/*.txt");
        List<PersistentVectorStore.SegmentRecord> segments = new ArrayList<>();

        for (Resource resource : resources) {
            String content = resource.getContentAsString(StandardCharsets.UTF_8);
            for (String segment : split(content, 500, 50)) {
                List<Double> embedding = ollamaClient.embed(segment).orElseGet(List::of);
                segments.add(new PersistentVectorStore.SegmentRecord(resource.getFilename(), segment, embedding));
            }
        }

        store.replaceAll(segments);
    }

    private List<String> split(String text, int maxLength, int overlap) {
        List<String> result = new ArrayList<>();
        String normalized = text.replace("\r\n", "\n").trim();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(normalized.length(), start + maxLength);
            result.add(normalized.substring(start, end).trim());
            if (end == normalized.length()) {
                break;
            }
            start = Math.max(0, end - overlap);
        }
        return result;
    }
}
