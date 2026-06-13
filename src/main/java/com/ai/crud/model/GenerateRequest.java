package com.ai.crud.model;

public class GenerateRequest {

    private String entityDescription;

    public GenerateRequest() {
    }

    public GenerateRequest(String entityDescription) {
        this.entityDescription = entityDescription;
    }

    public String getEntityDescription() {
        return entityDescription;
    }

    public void setEntityDescription(String entityDescription) {
        this.entityDescription = entityDescription;
    }
}
