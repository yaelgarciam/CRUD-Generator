package com.ai.crud.model;

import java.util.ArrayList;
import java.util.List;

public class EntitySpec {

    private String entityName;
    private List<FieldSpec> fields = new ArrayList<>();

    public EntitySpec() {
    }

    public EntitySpec(String entityName, List<FieldSpec> fields) {
        this.entityName = entityName;
        this.fields = fields;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public List<FieldSpec> getFields() {
        return fields;
    }

    public void setFields(List<FieldSpec> fields) {
        this.fields = fields;
    }

    public static class FieldSpec {
        private String name;
        private String javaType;

        public FieldSpec() {
        }

        public FieldSpec(String name, String javaType) {
            this.name = name;
            this.javaType = javaType;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getJavaType() {
            return javaType;
        }

        public void setJavaType(String javaType) {
            this.javaType = javaType;
        }
    }
}
