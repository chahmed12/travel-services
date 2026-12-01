package com.demo.hotel.config;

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
    public OpenAPI hotelServiceOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Hotel Service API")
                .version("v1")
                .description("Microservice Hôtel - gestion des chambres (CRUD V1, base H2 en mémoire)."));
    }
}
