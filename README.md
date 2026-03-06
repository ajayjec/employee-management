# Employee Management Application

A Spring Boot REST API for managing employee records.

## Tech Stack
- Java 17
- Spring Boot 3.5.11
- Spring Data JPA
- H2 In-Memory Database
- Maven

## Running the Application

```bash
./mvnw spring-boot:run
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/employees` | Create a new employee |

## H2 Console
Available at `http://localhost:8080/h2-console` during development.

## Running Tests

```bash
./mvnw test
```
