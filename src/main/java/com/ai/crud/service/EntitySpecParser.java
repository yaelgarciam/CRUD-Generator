package com.ai.crud.service;

import com.ai.crud.model.EntitySpec;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class EntitySpecParser {

    public EntitySpec parse(String entityDescription) {
        String cleaned = entityDescription == null ? "" : entityDescription.trim();
        String entityName = extractEntityName(cleaned);
        List<EntitySpec.FieldSpec> fields = extractFields(cleaned);

        if (fields.isEmpty()) {
            fields.add(new EntitySpec.FieldSpec("name", String.class.getSimpleName()));
            fields.add(new EntitySpec.FieldSpec("description", String.class.getSimpleName()));
        }

        return new EntitySpec(entityName, fields);
    }

    private String extractEntityName(String text) {
        String normalized = text.replaceAll("[^A-Za-z0-9 ]", " ").trim();
        String[] words = normalized.split("\\s+");
        for (int i = 0; i < words.length; i++) {
            if (words[i].equalsIgnoreCase("with") && i > 0) {
                return toPascalCase(words[i - 1]);
            }
        }
        if (words.length >= 2 && words[0].equalsIgnoreCase("a")) {
            return toPascalCase(words[1]);
        }
        return words.length == 0 || words[0].isBlank() ? "GeneratedEntity" : toPascalCase(words[0]);
    }

    private List<EntitySpec.FieldSpec> extractFields(String text) {
        int withIndex = text.toLowerCase(Locale.ROOT).indexOf("with");
        if (withIndex < 0) {
            return List.of();
        }
        String fieldPart = text.substring(withIndex + 4)
                .replace(".", "")
                .replace(" and ", ", ");

        List<EntitySpec.FieldSpec> fields = new ArrayList<>();
        for (String rawField : fieldPart.split(",")) {
            String field = rawField.trim();
            if (field.isBlank()) {
                continue;
            }
            fields.add(new EntitySpec.FieldSpec(toCamelCase(field), inferType(field)));
        }
        return fields;
    }

    private String inferType(String field) {
        String lower = field.toLowerCase(Locale.ROOT);
        if (lower.contains("price") || lower.contains("total") || lower.contains("amount") || lower.contains("cost")) {
            return BigDecimal.class.getSimpleName();
        }
        if (lower.contains("stock") || lower.contains("quantity") || lower.contains("count")) {
            return Integer.class.getSimpleName();
        }
        if (lower.contains("date") || lower.contains("created")) {
            return LocalDateTime.class.getSimpleName();
        }
        if (lower.contains("active") || lower.startsWith("is ")) {
            return Boolean.class.getSimpleName();
        }
        return String.class.getSimpleName();
    }

    public String toPascalCase(String text) {
        String camel = toCamelCase(text);
        return camel.isBlank() ? "GeneratedEntity" : camel.substring(0, 1).toUpperCase(Locale.ROOT) + camel.substring(1);
    }

    public String toCamelCase(String text) {
        String[] words = text.replaceAll("[^A-Za-z0-9 ]", " ").trim().split("\\s+");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (words[i].isBlank()) {
                continue;
            }
            String lower = words[i].toLowerCase(Locale.ROOT);
            if (i == 0) {
                result.append(lower);
            } else {
                result.append(lower.substring(0, 1).toUpperCase(Locale.ROOT)).append(lower.substring(1));
            }
        }
        return result.toString();
    }
}
