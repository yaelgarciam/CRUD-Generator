package com.ai.crud.service;

import com.ai.crud.model.EntitySpec;
import com.ai.crud.model.GeneratedCRUD;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DeterministicCrudTemplate {

    public GeneratedCRUD generate(EntitySpec spec) {
        GeneratedCRUD crud = new GeneratedCRUD();
        crud.setEntityName(spec.getEntityName());
        crud.setEntityCode(entity(spec));
        crud.setRepositoryCode(repository(spec));
        crud.setServiceCode(service(spec));
        crud.setControllerCode(controller(spec));
        crud.setRawResponse(join(crud));
        return crud;
    }

    public String join(GeneratedCRUD crud) {
        return """
                === Entity.java ===
                %s
                === Repository.java ===
                %s
                === Service.java ===
                %s
                === Controller.java ===
                %s
                """.formatted(crud.getEntityCode(), crud.getRepositoryCode(), crud.getServiceCode(), crud.getControllerCode());
    }

    private String entity(EntitySpec spec) {
        String entity = spec.getEntityName();
        String table = entity.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
        String imports = entityImports(spec);
        String fields = spec.getFields().stream()
                .map(field -> "    private %s %s;%n".formatted(field.getJavaType(), field.getName()))
                .collect(Collectors.joining("\n"));
        String accessors = spec.getFields().stream()
                .map(field -> accessor(field.getJavaType(), field.getName()))
                .collect(Collectors.joining("\n"));

        return """
                package com.ai.crud.entity;

                import jakarta.persistence.Entity;
                import jakarta.persistence.GeneratedValue;
                import jakarta.persistence.GenerationType;
                import jakarta.persistence.Id;
                import jakarta.persistence.Table;
                %s
                @Entity
                @Table(name = "%s")
                public class %s {

                    @Id
                    @GeneratedValue(strategy = GenerationType.AUTO)
                    private Long id;

                %s
                    public Long getId() {
                        return id;
                    }

                    public void setId(Long id) {
                        this.id = id;
                    }

                %s
                }
                """.formatted(imports, table, entity, fields, accessors);
    }

    private String repository(EntitySpec spec) {
        String entity = spec.getEntityName();
        return """
                package com.ai.crud.repository;

                import com.ai.crud.entity.%s;
                import org.springframework.data.jpa.repository.JpaRepository;

                public interface %sRepository extends JpaRepository<%s, Long> {
                }
                """.formatted(entity, entity, entity);
    }

    private String service(EntitySpec spec) {
        String entity = spec.getEntityName();
        String variable = lowerFirst(entity);
        return """
                package com.ai.crud.service;

                import com.ai.crud.entity.{{Entity}};
                import com.ai.crud.repository.{{Entity}}Repository;
                import jakarta.persistence.EntityNotFoundException;
                import org.springframework.stereotype.Service;
                import org.springframework.transaction.annotation.Transactional;

                import java.util.List;
                import java.util.Objects;

                @Service
                @Transactional
                public class {{Entity}}Service {

                    private final {{Entity}}Repository repository;

                    public {{Entity}}Service({{Entity}}Repository repository) {
                        this.repository = repository;
                    }

                    public {{Entity}} create({{Entity}} {{entityVar}}) {
                        Objects.requireNonNull({{entityVar}}, "{{entityVar}} must not be null");
                        {{entityVar}}.setId(null);
                        return repository.save({{entityVar}});
                    }

                    @Transactional(readOnly = true)
                    public List<{{Entity}}> findAll() {
                        return repository.findAll();
                    }

                    @Transactional(readOnly = true)
                    public {{Entity}} findById(Long id) {
                        Objects.requireNonNull(id, "id must not be null");
                        return repository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("{{Entity}} not found with id " + id));
                    }

                    public {{Entity}} update(Long id, {{Entity}} {{entityVar}}) {
                        Objects.requireNonNull({{entityVar}}, "{{entityVar}} must not be null");
                        {{Entity}} existing = findById(id);
                {{updateAssignments}}
                        return repository.save(existing);
                    }

                    public void delete(Long id) {
                        {{Entity}} existing = findById(id);
                        repository.delete(existing);
                    }
                }
                """
                .replace("{{Entity}}", entity)
                .replace("{{entityVar}}", variable)
                .replace("{{updateAssignments}}", updateAssignments(spec));
    }

    private String controller(EntitySpec spec) {
        String entity = spec.getEntityName();
        String variable = lowerFirst(entity);
        String path = entity.replaceAll("([a-z])([A-Z])", "$1-$2").toLowerCase(Locale.ROOT);
        return """
                package com.ai.crud.controller;

                import com.ai.crud.entity.{{Entity}};
                import com.ai.crud.service.{{Entity}}Service;
                import org.springframework.http.HttpStatus;
                import org.springframework.http.ResponseEntity;
                import org.springframework.web.bind.annotation.DeleteMapping;
                import org.springframework.web.bind.annotation.GetMapping;
                import org.springframework.web.bind.annotation.PathVariable;
                import org.springframework.web.bind.annotation.PostMapping;
                import org.springframework.web.bind.annotation.PutMapping;
                import org.springframework.web.bind.annotation.RequestBody;
                import org.springframework.web.bind.annotation.RequestMapping;
                import org.springframework.web.bind.annotation.RestController;

                import java.util.List;

                @RestController
                @RequestMapping("/api/v1/{{path}}")
                public class {{Entity}}Controller {

                    private final {{Entity}}Service service;

                    public {{Entity}}Controller({{Entity}}Service service) {
                        this.service = service;
                    }

                    @PostMapping
                    public ResponseEntity<{{Entity}}> create(@RequestBody {{Entity}} {{entityVar}}) {
                        return ResponseEntity.status(HttpStatus.CREATED).body(service.create({{entityVar}}));
                    }

                    @GetMapping
                    public ResponseEntity<List<{{Entity}}>> findAll() {
                        return ResponseEntity.ok(service.findAll());
                    }

                    @GetMapping("/{id}")
                    public ResponseEntity<{{Entity}}> findById(@PathVariable Long id) {
                        return ResponseEntity.ok(service.findById(id));
                    }

                    @PutMapping("/{id}")
                    public ResponseEntity<{{Entity}}> update(@PathVariable Long id, @RequestBody {{Entity}} {{entityVar}}) {
                        return ResponseEntity.ok(service.update(id, {{entityVar}}));
                    }

                    @DeleteMapping("/{id}")
                    public ResponseEntity<Void> delete(@PathVariable Long id) {
                        service.delete(id);
                        return ResponseEntity.noContent().build();
                    }
                }
                """
                .replace("{{Entity}}", entity)
                .replace("{{entityVar}}", variable)
                .replace("{{path}}", path);
    }

    private String updateAssignments(EntitySpec spec) {
        return spec.getFields().stream()
                .map(field -> "        existing.set%s(%s.get%s());"
                        .formatted(upperFirst(field.getName()), lowerFirst(spec.getEntityName()), upperFirst(field.getName())))
                .collect(Collectors.joining("\n"));
    }

    private String entityImports(EntitySpec spec) {
        Set<String> types = spec.getFields().stream().map(EntitySpec.FieldSpec::getJavaType).collect(Collectors.toSet());
        StringBuilder imports = new StringBuilder();
        if (types.contains("BigDecimal")) {
            imports.append("import java.math.BigDecimal;\n");
        }
        if (types.contains("LocalDateTime")) {
            imports.append("import java.time.LocalDateTime;\n");
        }
        return imports.toString();
    }

    private String accessor(String type, String field) {
        String suffix = upperFirst(field);
        return """
                    public %s get%s() {
                        return %s;
                    }

                    public void set%s(%s %s) {
                        this.%s = %s;
                    }
                """.formatted(type, suffix, field, suffix, type, field, field, field);
    }

    private String upperFirst(String value) {
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }

    private String lowerFirst(String value) {
        return value.substring(0, 1).toLowerCase(Locale.ROOT) + value.substring(1);
    }
}
