package com.example.news_portal.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "News Portal REST API",
                version = "1.0.0",
                description = "Документація OpenAPI 3 для RESTful сервісу «Новини»" +
                        "(CRUD, фільтрація, пагінація, RFC 7386 та RFC 6902)"
        ),
        servers = {
                @Server(url = "http://localhost:8081", description = "Локальний сервер")
        }
)
public class OpenApiConfig {
}