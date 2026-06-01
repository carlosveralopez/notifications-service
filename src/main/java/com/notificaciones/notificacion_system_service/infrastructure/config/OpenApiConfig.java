package com.notificaciones.notificacion_system_service.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI notificationsOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Motor de Notificaciones y Alertas")
                .description("API para la gestion de plantillas y el envio de notificaciones por email")
                .version("1.0.0"));
    }
}
