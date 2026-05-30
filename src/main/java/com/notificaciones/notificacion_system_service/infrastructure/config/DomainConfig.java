package com.notificaciones.notificacion_system_service.infrastructure.config;

import com.notificaciones.notificacion_system_service.domain.service.RetryPolicy;
import com.notificaciones.notificacion_system_service.domain.service.TemplateRenderer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Expone como beans los servicios de dominio puros (sin anotaciones de Spring) y los construye
 * a partir de la configuracion de negocio.
 */
@Configuration
@EnableConfigurationProperties(NotificationProperties.class)
public class DomainConfig {

    @Bean
    public TemplateRenderer templateRenderer() {
        return new TemplateRenderer();
    }

    @Bean
    public RetryPolicy retryPolicy(NotificationProperties properties) {
        NotificationProperties.Retry retry = properties.getRetry();
        return new RetryPolicy(retry.getMaxAttempts(), retry.getBaseDelayMinutes(), retry.getMultiplier());
    }
}
