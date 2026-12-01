package com.demo.flight.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Métadonnées de la documentation OpenAPI (Swagger UI).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI flightServiceOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Flight Service API")
                .version("v1")
                .description("Microservice Vols - gestion des vols (CRUD V1, base H2 en mémoire)."));
    }
}
