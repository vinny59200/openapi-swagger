#!/usr/bin/env bash
set -euo pipefail
echo "Starting Dev Oracle API..."
echo "Swagger UI: http://localhost:8080/swagger-ui.html"
echo "OpenAPI JSON: http://localhost:8080/v3/api-docs"
mvn spring-boot:run
