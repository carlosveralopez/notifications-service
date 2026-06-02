package com.notificaciones.notificacion_system_service.support;

import com.notificaciones.notificacion_system_service.application.port.out.NotificationResultPublisher;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Base comun para los tests de integracion que no necesitan Kafka. Comparten configuracion (y por
 * tanto el mismo contexto cacheado y la misma base H2), de modo que Flyway y el esquema de Batch
 * se inicializan una sola vez. El publisher de Kafka se sustituye por un mock.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    @MockitoBean
    protected NotificationResultPublisher resultPublisher;
}
