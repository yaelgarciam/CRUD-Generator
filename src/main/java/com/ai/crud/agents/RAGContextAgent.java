package com.ai.crud.agents;

import com.ai.crud.rag.PersistentVectorStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RAGContextAgent {

    private static final Logger log = LoggerFactory.getLogger(RAGContextAgent.class);
    private final PersistentVectorStore store;

    public RAGContextAgent(PersistentVectorStore store) {
        this.store = store;
    }

    public String retrieveContext(String entityDescription) {
        List<PersistentVectorStore.SegmentRecord> matches = store.search(entityDescription, 5);
        if (matches.isEmpty()) {
            matches = store.all().stream().limit(5).toList();
        }

        StringBuilder context = new StringBuilder();
        for (PersistentVectorStore.SegmentRecord match : matches) {
            log.info("Retrieved RAG segment from {}: {}", match.source(), match.text());
            context.append("Source: ").append(match.source()).append('\n')
                    .append(match.text()).append("\n\n");
        }
        return context.toString().trim();
    }
}
