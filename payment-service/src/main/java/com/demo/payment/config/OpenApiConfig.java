package com.demo.payment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Métadonnées de la documentation OpenAPI (affichées dans Swagger UI).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentServiceOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Payment Service API")
                .version("v1")
                .description("Microservice Paiement - gestion des comptes (CRUD V1, base H2 en mémoire)."));
    }
}
