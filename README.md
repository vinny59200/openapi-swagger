# Dev Oracle API

Tiny **Spring Boot 4 + OpenAPI 3.1 + Swagger UI** demo app with funny developer endpoints.

## Requirements

- Java 21+
- Maven 3.6.3+

## Run

```bash
mvn spring-boot:run
```

## Demo URLs

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- OpenAPI YAML: http://localhost:8080/v3/api-docs.yaml

## Endpoints

```http
GET /api/oracle/developer-type
```

```http
POST /api/oracle/dev-horoscope
Content-Type: application/json

{
  "day": "2026-05-28"
}
```

```http
POST /api/oracle/ci-success-rate
Content-Type: application/json

{
  "branchName": "feature/openapi-demo"
}
```
