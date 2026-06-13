# CRUD Generator Agent with RAG

Example project that generates CRUD components in Java using Spring Boot and a language model to guide the construction of entities, repositories, services, and controllers.

## What the project does

- Takes natural language entity descriptions, for example:
  - `A Product with name, price, category, and stock quantity`
- Converts that description into a Java entity with inferred fields.
- Generates full CRUD code for:
  - `Entity`
  - `Repository`
  - `Service`
  - `Controller`
- Uses Spring Boot and JPA to expose the functionality as a web application.
- Includes a RAG-based approach (Retrieval-Augmented Generation) to preserve context and use prior knowledge.

## Main technologies

- Java 17
- Spring Boot 3.3.2
- Spring Web
- Spring Data JPA
- H2 Database (runtime)
- Langchain4j with Ollama adapter

## How to run the project

1. Make sure Java 17 and Maven are installed.
2. Open a terminal at the project root:

```bash
cd FinalCrud
```

3. Run the application with Maven:

```bash
mvn spring-boot:run
```

4. Alternatively, build a JAR and run it:

```bash
mvn clean package
java -jar target/crud-generator-1.0.0.jar
```

5. The application starts from the main class `com.ai.crud.CrudGeneratorApplication`.

## Evidence

The following screenshots show the completed output and generated CRUD results:


<img src="docs/evidencias/resultado-completo.jpg">
<img src="docs/evidencias/resultado-completo2.png">


## Team members

- José Emilio Inzunza García | A01644973
- Yael García Morelos | A01352461
- Patricio Blanco Rafols | A01642057
- Arturo Gómez Gómez | A07106692
- Andrés Gallego López | A01645740
