# Samro

REST API for event planning and business matching, built with Spring Boot 4.x and JdbcTemplate. Designed for integration with Spring AI agentic APIs.

## Requirements

- **Java 21** (Spring Boot 4 requires Java 21+)
- **Gradle 8.14+** (or 9.x - wrapper included)
- **MySQL 8** or **Aurora MySQL**

## Quick Start

1. Create the database:
   ```sql
   CREATE DATABASE IF NOT EXISTS event_agent;
   ```

2. Configure `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/event_agent
       username: your_user
       password: your_password
   ```

3. Run the application:
   ```bash
   ./gradlew bootRun
   ```

4. API base URL: `http://localhost:8080/api/v1`

## Tech Stack

- **Spring Boot 4.0.4**
- **Spring JDBC** (JdbcTemplate / NamedParameterJdbcTemplate)
- **Flyway** for schema migrations
- **MySQL** driver
- **Lombok**
- **Bean Validation**

## Project Structure

```
src/main/java/com/samro/
├── config/          # App configuration (PasswordEncoder, etc.)
├── controller/      # REST controllers
├── dao/             # Data Access Objects (JdbcTemplate)
├── domain/          # Domain models (POJOs)
├── dto/             # Request/response DTOs
├── exception/       # Global exception handler
├── mapper/          # Domain ↔ DTO mappers
└── service/         # Business logic
```

## API Documentation

See [docs/API_SPEC.md](docs/API_SPEC.md) for the full API specification.

## Spring AI Integration

This API is built on Spring Boot 4.x for compatibility with **Spring AI 2.x**, which supports agentic workflows. You can add Spring AI dependencies to enable:

- Function/tool calling for agents
- Structured outputs for planning
- RAG over event and business data

Example `build.gradle` addition:
```groovy
implementation 'org.springframework.ai:spring-ai-core'
// Add provider-specific starters as needed
```
