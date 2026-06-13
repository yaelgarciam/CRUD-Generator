package com.ai.crud.agents;

import com.ai.crud.model.EntitySpec;
import com.ai.crud.model.GeneratedCRUD;
import com.ai.crud.service.DeterministicCrudTemplate;
import com.ai.crud.service.EntitySpecParser;
import com.ai.crud.service.OllamaClient;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class CodeGeneratorAgent {

    private static final Pattern ENTITY_MARKER = Pattern.compile("===\\s*Entity\\.java\\s*===", Pattern.CASE_INSENSITIVE);
    private static final Pattern REPOSITORY_MARKER = Pattern.compile("===\\s*Repository\\.java\\s*===", Pattern.CASE_INSENSITIVE);
    private static final Pattern SERVICE_MARKER = Pattern.compile("===\\s*Service\\.java\\s*===", Pattern.CASE_INSENSITIVE);
    private static final Pattern CONTROLLER_MARKER = Pattern.compile("===\\s*Controller\\.java\\s*===", Pattern.CASE_INSENSITIVE);

    private final OllamaClient model;
    private final RAGContextAgent ragAgent;
    private final EntitySpecParser parser;
    private final DeterministicCrudTemplate template;

    public CodeGeneratorAgent(OllamaClient model, RAGContextAgent ragAgent, EntitySpecParser parser, DeterministicCrudTemplate template) {
        this.model = model;
        this.ragAgent = ragAgent;
        this.parser = parser;
        this.template = template;
    }

    public GeneratedCRUD generate(String entityDescription) {
        String context = ragAgent.retrieveContext(entityDescription);
        return generateWithContext(entityDescription, context);
    }

    public GeneratedCRUD generateWithoutRag(String entityDescription) {
        return generateWithContext(entityDescription, "");
    }

    public GeneratedCRUD generateWithContext(String entityDescription, String context) {
        EntitySpec spec = parser.parse(entityDescription);
        String prompt = """
                You are a senior Java developer. Use these project conventions:
                %s

                Generate a complete Spring Boot CRUD for: %s

                Return ONLY valid Java code. Generate four files, each starting with:
                === Entity.java ===
                === Repository.java ===
                === Service.java ===
                === Controller.java ===
                """.formatted(context, entityDescription);

        return model.generate(prompt)
                .filter(response -> looksSafe(response, spec))
                .map(response -> parseResponse(response, spec))
                .orElseGet(() -> template.generate(spec));
    }

    private boolean looksSafe(String response, EntitySpec spec) {
        String entity = spec.getEntityName();
        String lowerEntity = entity.substring(0, 1).toLowerCase() + entity.substring(1);
        return ENTITY_MARKER.matcher(response).find()
                && REPOSITORY_MARKER.matcher(response).find()
                && SERVICE_MARKER.matcher(response).find()
                && CONTROLLER_MARKER.matcher(response).find()
                && !response.contains("new " + lowerEntity + "()")
                && !response.contains("List<" + lowerEntity + ">")
                && !response.contains(entity + " " + entity)
                && !response.contains(lowerEntity + " existing")
                && !response.contains("\n" + entity + "\n");
    }

    private GeneratedCRUD parseResponse(String response, EntitySpec spec) {
        if (!ENTITY_MARKER.matcher(response).find()
                || !REPOSITORY_MARKER.matcher(response).find()
                || !SERVICE_MARKER.matcher(response).find()
                || !CONTROLLER_MARKER.matcher(response).find()) {
            return template.generate(spec);
        }

        GeneratedCRUD crud = new GeneratedCRUD();
        crud.setEntityName(spec.getEntityName());
        crud.setRawResponse(response);
        crud.setEntityCode(section(response, ENTITY_MARKER, REPOSITORY_MARKER));
        crud.setRepositoryCode(section(response, REPOSITORY_MARKER, SERVICE_MARKER));
        crud.setServiceCode(section(response, SERVICE_MARKER, CONTROLLER_MARKER));
        crud.setControllerCode(section(response, CONTROLLER_MARKER, null));
        return crud;
    }

    private String section(String text, Pattern startPattern, Pattern nextPattern) {
        var start = startPattern.matcher(text);
        if (!start.find()) {
            return "";
        }
        int from = start.end();
        int to = text.length();
        if (nextPattern != null) {
            var next = nextPattern.matcher(text);
            if (next.find(from)) {
                to = next.start();
            }
        }
        return text.substring(from, to).replace("```java", "").replace("```", "").trim();
    }
}
