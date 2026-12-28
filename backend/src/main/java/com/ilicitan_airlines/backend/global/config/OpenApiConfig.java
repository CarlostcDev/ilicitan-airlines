package com.ilicitan_airlines.backend.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI ilicitanAirlinesOpenApi() {
        return new OpenAPI().info(new Info().title("Ilicitan Airlines API").version("1.0")
                        .description("API de búsqueda, reservas, pagos de prueba, check-in y embarque"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme().type(SecurityScheme.Type.HTTP)
                                .scheme("bearer").bearerFormat("JWT").description("Token de acceso de la cuenta autenticada"))
                        .addSecuritySchemes("reservationAccess", new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER).name("X-Reservation-Token")
                                .description("Token temporal de acceso a una reserva añadida por localizador y nombre")));
    }
}
