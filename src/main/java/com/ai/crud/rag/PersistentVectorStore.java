package com.ai.crud.rag;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class PersistentVectorStore {

    private final Path storePath;
    private final ObjectMapper objectMapper;
    private final List<SegmentRecord> records = new ArrayList<>();

    public PersistentVectorStore(String storePath, ObjectMapper objectMapper) {
        this.storePath = Path.of(storePath);
        this.objectMapper = objectMapper;
        load();
    }

    public synchronized void replaceAll(List<SegmentRecord> newRecords) {
        records.clear();
        records.addAll(newRecords);
        save();
    }

    public synchronized void add(SegmentRecord record) {
        boolean exists = records.stream().anyMatch(current -> current.text().equals(record.text()));
        if (!exists) {
            records.add(record);
            save();
        }
    }

    public synchronized List<SegmentRecord> search(String query, int maxResults) {
        Set<String> queryTerms = tokenize(query);
        return records.stream()
                .map(record -> new ScoredSegment(record, score(record, queryTerms)))
                .filter(scored -> scored.score() > 0)
                .sorted(Comparator.comparingDouble(ScoredSegment::score).reversed())
                .limit(maxResults)
                .map(ScoredSegment::record)
                .toList();
    }

    public synchronized List<SegmentRecord> all() {
        return List.copyOf(records);
    }

    private double score(SegmentRecord record, Set<String> queryTerms) {
        Set<String> segmentTerms = tokenize(record.text());
        double overlap = queryTerms.stream().filter(segmentTerms::contains).count();
        double sourceBoost = record.source().contains("java-conventions") ? 0.5 : 0.0;
        return overlap + sourceBoost;
    }

    private Set<String> tokenize(String text) {
        return List.of(text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")).stream()
                .filter(token -> token.length() > 2)
                .collect(Collectors.toSet());
    }

    private void load() {
        if (!Files.exists(storePath)) {
            return;
        }
        try {
            records.addAll(objectMapper.readValue(storePath.toFile(), new TypeReference<List<SegmentRecord>>() {
            }));
        } catch (IOException ignored) {
            records.clear();
        }
    }

    private void save() {
        try {
            Path parent = storePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(storePath.toFile(), records);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not persist vector store at " + storePath, ex);
        }
    }

    public record SegmentRecord(String source, String text, List<Double> embedding) {
    }

    private record ScoredSegment(SegmentRecord record, double score) {
    }
}
