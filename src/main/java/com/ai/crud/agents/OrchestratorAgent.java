package com.ai.crud.agents;

import com.ai.crud.model.CRUDResult;
import com.ai.crud.model.GeneratedCRUD;
import com.ai.crud.service.FileWriterService;
import com.ai.crud.service.KnowledgeBaseUpdater;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrchestratorAgent {

    private final CodeGeneratorAgent codeAgent;
    private final TestGeneratorAgent testAgent;
    private final RAGContextAgent ragAgent;
    private final FileWriterService fileWriterService;
    private final KnowledgeBaseUpdater knowledgeBaseUpdater;

    public OrchestratorAgent(CodeGeneratorAgent codeAgent, TestGeneratorAgent testAgent, RAGContextAgent ragAgent,
                             FileWriterService fileWriterService, KnowledgeBaseUpdater knowledgeBaseUpdater) {
        this.codeAgent = codeAgent;
        this.testAgent = testAgent;
        this.ragAgent = ragAgent;
        this.fileWriterService = fileWriterService;
        this.knowledgeBaseUpdater = knowledgeBaseUpdater;
    }

    public CRUDResult generateComplete(String entityDescription) {
        String context = ragAgent.retrieveContext(entityDescription);
        GeneratedCRUD crud = codeAgent.generateWithContext(entityDescription, context);
        String serviceTests = testAgent.generateTests(crud.getServiceCode(), crud.getEntityName() + "Service");
        List<String> savedFiles = fileWriterService.save(crud, serviceTests);
        knowledgeBaseUpdater.updateKnowledgeBase(crud);
        return new CRUDResult(crud, serviceTests, savedFiles, context);
    }
}
