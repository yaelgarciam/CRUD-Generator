package com.ai.crud.agents;

import com.ai.crud.service.OllamaClient;
import org.springframework.stereotype.Service;

@Service
public class TestGeneratorAgent {

    private final OllamaClient model;

    public TestGeneratorAgent(OllamaClient model) {
        this.model = model;
    }

    public String generateTests(String javaSourceCode, String className) {
        String prompt = """
                You are an expert in Java testing. Generate comprehensive JUnit 5 tests
                for the following class. Requirements:
                - Use @ExtendWith(MockitoExtension.class)
                - Mock all dependencies with @Mock
                - Cover: happy path, null inputs, edge cases, exception scenarios
                - Use descriptive test method names (given_when_then pattern)
                - Minimum 5 test methods for Service classes

                Class to test:
                %s
                """.formatted(javaSourceCode);

        return model.generate(prompt)
                .filter(response -> response.contains("@ExtendWith(MockitoExtension.class)")
                        && response.contains("@Mock")
                        && response.contains("@Test")
                        && !response.contains("new product()")
                        && !response.contains("new invoice()")
                        && !response.contains("new supplier()"))
                .orElseGet(() -> deterministicServiceTest(className));
    }

    private String deterministicServiceTest(String className) {
        String serviceClass = className.endsWith("Service") ? className : className + "Service";
        String entity = serviceClass.replace("Service", "");
        String entityVar = entity.substring(0, 1).toLowerCase() + entity.substring(1);
        return """
                package com.ai.crud.service;

                import com.ai.crud.entity.{{Entity}};
                import com.ai.crud.repository.{{Entity}}Repository;
                import jakarta.persistence.EntityNotFoundException;
                import org.junit.jupiter.api.Test;
                import org.junit.jupiter.api.extension.ExtendWith;
                import org.mockito.InjectMocks;
                import org.mockito.Mock;
                import org.mockito.junit.jupiter.MockitoExtension;

                import java.util.List;
                import java.util.Optional;

                import static org.junit.jupiter.api.Assertions.assertEquals;
                import static org.junit.jupiter.api.Assertions.assertThrows;
                import static org.mockito.Mockito.verify;
                import static org.mockito.Mockito.when;

                @ExtendWith(MockitoExtension.class)
                class {{ServiceClass}}Test {

                    @Mock
                    private {{Entity}}Repository repository;

                    @InjectMocks
                    private {{ServiceClass}} service;

                    @Test
                    void givenValid{{Entity}}_whenCreate_thenSavesEntity() {
                        {{Entity}} {{entityVar}} = new {{Entity}}();
                        {{Entity}} saved = new {{Entity}}();
                        saved.setId(1L);
                        when(repository.save({{entityVar}})).thenReturn(saved);

                        {{Entity}} result = service.create({{entityVar}});

                        assertEquals(1L, result.getId());
                        verify(repository).save({{entityVar}});
                    }

                    @Test
                    void givenNull{{Entity}}_whenCreate_thenThrowsException() {
                        assertThrows(NullPointerException.class, () -> service.create(null));
                    }

                    @Test
                    void givenExistingId_whenFindById_thenReturnsEntity() {
                        {{Entity}} {{entityVar}} = new {{Entity}}();
                        {{entityVar}}.setId(1L);
                        when(repository.findById(1L)).thenReturn(Optional.of({{entityVar}}));

                        {{Entity}} result = service.findById(1L);

                        assertEquals(1L, result.getId());
                    }

                    @Test
                    void givenMissingId_whenFindById_thenThrowsEntityNotFoundException() {
                        when(repository.findById(99L)).thenReturn(Optional.empty());

                        assertThrows(EntityNotFoundException.class, () -> service.findById(99L));
                    }

                    @Test
                    void givenRepositoryData_whenFindAll_thenReturnsAllEntities() {
                        when(repository.findAll()).thenReturn(List.of(new {{Entity}}(), new {{Entity}}()));

                        List<{{Entity}}> result = service.findAll();

                        assertEquals(2, result.size());
                    }

                    @Test
                    void givenExistingId_whenDelete_thenDeletesEntity() {
                        {{Entity}} {{entityVar}} = new {{Entity}}();
                        when(repository.findById(1L)).thenReturn(Optional.of({{entityVar}}));

                        service.delete(1L);

                        verify(repository).delete({{entityVar}});
                    }
                }
                """
                .replace("{{Entity}}", entity)
                .replace("{{ServiceClass}}", serviceClass)
                .replace("{{entityVar}}", entityVar);
    }
}
