package com.ai.crud.service;

import com.ai.crud.config.CrudGeneratorProperties;
import com.ai.crud.model.GeneratedCRUD;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class FileWriterService {

    private final CrudGeneratorProperties properties;

    public FileWriterService(CrudGeneratorProperties properties) {
        this.properties = properties;
    }

    public List<String> save(GeneratedCRUD crud, String serviceTests) {
        try {
            Path dir = Path.of(properties.getOutputDir(), crud.getEntityName());
            Files.createDirectories(dir);
            List<String> paths = new ArrayList<>();
            paths.add(write(dir.resolve("Entity.java"), crud.getEntityCode()));
            paths.add(write(dir.resolve("Repository.java"), crud.getRepositoryCode()));
            paths.add(write(dir.resolve("Service.java"), crud.getServiceCode()));
            paths.add(write(dir.resolve("Controller.java"), crud.getControllerCode()));
            paths.add(write(dir.resolve("ServiceTest.java"), serviceTests));
            return paths;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save generated CRUD files", ex);
        }
    }

    private String write(Path path, String content) throws IOException {
        Files.writeString(path, content, StandardCharsets.UTF_8);
        return path.toString();
    }
}
