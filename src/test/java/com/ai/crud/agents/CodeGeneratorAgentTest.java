package com.ai.crud.agents;

import com.ai.crud.config.CrudGeneratorProperties;
import com.ai.crud.model.GeneratedCRUD;
import com.ai.crud.rag.PersistentVectorStore;
import com.ai.crud.service.DeterministicCrudTemplate;
import com.ai.crud.service.EntitySpecParser;
import com.ai.crud.service.OllamaClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CodeGeneratorAgentTest {

    @Test
    void givenOllamaUnavailable_whenGenerate_thenUsesDeterministicTemplate() {
        CrudGeneratorProperties properties = new CrudGeneratorProperties();
        properties.getOllama().setBaseUrl("http://localhost:1");
        OllamaClient client = new OllamaClient(RestClient.builder().baseUrl("http://localhost:1").build(), properties);
        PersistentVectorStore store = new PersistentVectorStore("target/test-vector-store.json", new ObjectMapper());
        store.replaceAll(List.of(new PersistentVectorStore.SegmentRecord("java-conventions.txt", "All entities use @Entity.", List.of())));
        CodeGeneratorAgent agent = new CodeGeneratorAgent(client, new RAGContextAgent(store),
                new EntitySpecParser(), new DeterministicCrudTemplate());

        GeneratedCRUD crud = agent.generate("A Product with name, price, stock quantity");

        assertTrue(crud.getEntityCode().contains("@Entity"));
        assertTrue(crud.getRepositoryCode().contains("JpaRepository<Product, Long>"));
        assertTrue(crud.getServiceCode().contains("@Transactional"));
        assertTrue(crud.getServiceCode().contains("Product existing = findById(id);"));
        assertTrue(crud.getServiceCode().contains("existing.setStockQuantity(product.getStockQuantity());"));
        assertTrue(crud.getControllerCode().contains("@RestController"));
        assertTrue(crud.getControllerCode().contains("ResponseEntity<List<Product>>"));
    }
}
