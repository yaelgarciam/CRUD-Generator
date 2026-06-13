package com.ai.crud.service;

import com.ai.crud.model.EntitySpec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EntitySpecParserTest {

    private final EntitySpecParser parser = new EntitySpecParser();

    @Test
    void givenPlainEnglishDescription_whenParse_thenExtractsEntityAndFields() {
        EntitySpec spec = parser.parse("A Product with name, price, category, and stock quantity");

        assertEquals("Product", spec.getEntityName());
        assertEquals("name", spec.getFields().get(0).getName());
        assertEquals("BigDecimal", spec.getFields().get(1).getJavaType());
        assertEquals("Integer", spec.getFields().get(3).getJavaType());
    }
}
