package com.ai.crud.model;

import java.util.List;

public class CRUDResult {

    private GeneratedCRUD crud;
    private String serviceTests;
    private List<String> savedFiles;
    private String retrievedContext;

    public CRUDResult() {
    }

    public CRUDResult(GeneratedCRUD crud, String serviceTests, List<String> savedFiles, String retrievedContext) {
        this.crud = crud;
        this.serviceTests = serviceTests;
        this.savedFiles = savedFiles;
        this.retrievedContext = retrievedContext;
    }

    public GeneratedCRUD getCrud() {
        return crud;
    }

    public void setCrud(GeneratedCRUD crud) {
        this.crud = crud;
    }

    public String getServiceTests() {
        return serviceTests;
    }

    public void setServiceTests(String serviceTests) {
        this.serviceTests = serviceTests;
    }

    public List<String> getSavedFiles() {
        return savedFiles;
    }

    public void setSavedFiles(List<String> savedFiles) {
        this.savedFiles = savedFiles;
    }

    public String getRetrievedContext() {
        return retrievedContext;
    }

    public void setRetrievedContext(String retrievedContext) {
        this.retrievedContext = retrievedContext;
    }
}
