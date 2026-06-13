package com.ai.crud.controller;

import com.ai.crud.agents.OrchestratorAgent;
import com.ai.crud.model.CRUDResult;
import com.ai.crud.model.GeneratedCRUD;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GeneratorControllerTest {

    @Test
    void givenRequest_whenGenerate_thenReturnsCrudResult() throws Exception {
        GeneratedCRUD crud = new GeneratedCRUD();
        crud.setEntityName("Product");
        OrchestratorAgent orchestrator = Mockito.mock(OrchestratorAgent.class);
        Mockito.when(orchestrator.generateComplete(eq("A Product with name")))
                .thenReturn(new CRUDResult(crud, "tests", List.of("src/generated/Product/Entity.java"), "context"));
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new GeneratorController(orchestrator)).build();

        mockMvc.perform(post("/api/generator/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"entityDescription\":\"A Product with name\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.crud.entityName").value("Product"));
    }
}
