package com.ai.crud.service;

import com.ai.crud.model.GeneratedCRUD;
import com.ai.crud.rag.PersistentVectorStore;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseUpdater {

    private final PersistentVectorStore store;

    public KnowledgeBaseUpdater(PersistentVectorStore store) {
        this.store = store;
    }

    public void updateKnowledgeBase(GeneratedCRUD crud) {
        String line = "Existing entity: %s%nFields: id (Long), %s%n".formatted(
                crud.getEntityName(),
                fieldsFromEntity(crud.getEntityCode()).stream()
                        .map(field -> field.name() + " (" + field.type() + ")")
                        .collect(Collectors.joining(", "))
        );

        Path path = Path.of("src/main/resources/knowledge-base/existing-entities.txt");
        try {
            String current = Files.exists(path) ? Files.readString(path, StandardCharsets.UTF_8) : "";
            String updated = upsertEntityBlock(current, crud.getEntityName(), line);
            Files.writeString(path, updated.stripTrailing() + "\n", StandardCharsets.UTF_8);
            store.add(new PersistentVectorStore.SegmentRecord("existing-entities.txt", line, List.of()));
        } catch (IOException ex) {
            throw new IllegalStateException("Could not update knowledge base", ex);
        }
    }

    private List<GeneratedField> fieldsFromEntity(String entityCode) {
        Pattern pattern = Pattern.compile("private\\s+([A-Za-z0-9_<>]+)\\s+([A-Za-z0-9_]+);");
        var matcher = pattern.matcher(entityCode);
        List<GeneratedField> fields = new java.util.ArrayList<>();
        while (matcher.find()) {
            if (!matcher.group(2).equals("id")) {
                fields.add(new GeneratedField(matcher.group(2), matcher.group(1)));
            }
        }
        return fields;
    }

    private String upsertEntityBlock(String current, String entityName, String replacement) {
        String pattern = "(?s)Existing entity: " + Pattern.quote(entityName) + "\\RFields: .*?(\\R\\R|$)";
        if (Pattern.compile(pattern).matcher(current).find()) {
            return current.replaceFirst(pattern, Matcher.quoteReplacement(replacement + "\n"));
        }
        return current.stripTrailing() + "\n\n" + replacement;
    }

    private record GeneratedField(String name, String type) {
    }
}
