package com.ai.crud.agents;

import com.ai.crud.rag.PersistentVectorStore;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RAGContextAgentTest {

    @TempDir
    Path tempDir;

    @Test
    void givenMatchingQuery_whenRetrieveContext_thenReturnsRelevantSegment() {
        PersistentVectorStore store = new PersistentVectorStore(tempDir.resolve("store.json").toString(), new ObjectMapper());
        store.replaceAll(List.of(
                new PersistentVectorStore.SegmentRecord("java-conventions.txt", "Repositories extend JpaRepository<Entity, Long>.", List.of()),
                new PersistentVectorStore.SegmentRecord("other.txt", "Unrelated text", List.of())
        ));
        RAGContextAgent agent = new RAGContextAgent(store);

        String context = agent.retrieveContext("A Product repository with id");

        assertTrue(context.contains("JpaRepository"));
    }
}
