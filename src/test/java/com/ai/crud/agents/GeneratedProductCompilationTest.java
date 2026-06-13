package com.ai.crud.agents;

import org.junit.jupiter.api.Test;

import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratedProductCompilationTest {

    @Test
    void givenGeneratedProductFiles_whenCompiledTogether_thenCompilationSucceeds() throws Exception {
        Path sourceDir = Path.of("src/generated/Product");
        assertTrue(Files.exists(sourceDir.resolve("Entity.java")));
        assertTrue(Files.exists(sourceDir.resolve("Repository.java")));
        assertTrue(Files.exists(sourceDir.resolve("Service.java")));
        assertTrue(Files.exists(sourceDir.resolve("Controller.java")));
        assertTrue(Files.exists(sourceDir.resolve("ServiceTest.java")));

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "Run tests with a JDK, not a JRE");

        Path outputDir = Path.of("target/generated-product-compile-check");
        Path compileSourceDir = outputDir.resolve("sources");
        Files.createDirectories(outputDir);
        Files.createDirectories(compileSourceDir);

        List<File> compileFiles = List.of(
                copyAs(sourceDir.resolve("Entity.java"), compileSourceDir.resolve("Product.java")),
                copyAs(sourceDir.resolve("Repository.java"), compileSourceDir.resolve("ProductRepository.java")),
                copyAs(sourceDir.resolve("Service.java"), compileSourceDir.resolve("ProductService.java")),
                copyAs(sourceDir.resolve("Controller.java"), compileSourceDir.resolve("ProductController.java")),
                copyAs(sourceDir.resolve("ServiceTest.java"), compileSourceDir.resolve("ProductServiceTest.java"))
        );

        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null)) {
            List<String> options = List.of(
                    "-classpath", System.getProperty("java.class.path"),
                    "-d", outputDir.toString()
            );
            Boolean result = compiler.getTask(
                    null,
                    fileManager,
                    null,
                    options,
                    null,
                    fileManager.getJavaFileObjectsFromFiles(compileFiles)
            ).call();
            assertEquals(Boolean.TRUE, result);
        }
    }

    private File copyAs(Path source, Path target) throws Exception {
        Files.copy(source, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return target.toFile();
    }
}
