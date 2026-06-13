package com.ai.crud.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "crud-generator")
public class CrudGeneratorProperties {

    private String outputDir = "src/generated";
    private String vectorStoreFile = "data/vector-store.json";
    private final Ollama ollama = new Ollama();

    public String getOutputDir() {
        return outputDir;
    }

    public void setOutputDir(String outputDir) {
        this.outputDir = outputDir;
    }

    public String getVectorStoreFile() {
        return vectorStoreFile;
    }

    public void setVectorStoreFile(String vectorStoreFile) {
        this.vectorStoreFile = vectorStoreFile;
    }

    public Ollama getOllama() {
        return ollama;
    }

    public static class Ollama {
        private String baseUrl = "http://localhost:11434";
        private String chatModel = "qwen2.5:3b";
        private String embeddingModel = "nomic-embed-text";
        private int timeoutSeconds = 180;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getChatModel() {
            return chatModel;
        }

        public void setChatModel(String chatModel) {
            this.chatModel = chatModel;
        }

        public String getEmbeddingModel() {
            return embeddingModel;
        }

        public void setEmbeddingModel(String embeddingModel) {
            this.embeddingModel = embeddingModel;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }
    }
}
