package com.ai.crud.controller;

import com.ai.crud.agents.OrchestratorAgent;
import com.ai.crud.model.CRUDResult;
import com.ai.crud.model.GenerateRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/generator")
public class GeneratorController {

    private final OrchestratorAgent orchestrator;

    public GeneratorController(OrchestratorAgent orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/generate")
    public ResponseEntity<CRUDResult> generate(@RequestBody GenerateRequest req) {
        return ResponseEntity.ok(orchestrator.generateComplete(req.getEntityDescription()));
    }
}
