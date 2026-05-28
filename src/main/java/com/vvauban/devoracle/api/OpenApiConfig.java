package com.vvauban.devoracle.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Dev Oracle API",
                version = "1.0.0",
                description = "A tiny Spring Boot 4 API exposing funny developer endpoints for a Swagger/OpenAPI video demo.",
                contact = @Contact(name = "Vincent", url = "https://vvauban.com"),
                license = @License(name = "Demo code - use it freely")
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local demo server")
)
class OpenApiConfig {
}
