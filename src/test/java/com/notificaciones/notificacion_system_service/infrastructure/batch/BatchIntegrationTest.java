package com.notificaciones.notificacion_system_service.infrastructure.batch;

import com.notificaciones.notificacion_system_service.application.port.in.RunBatchUseCase;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationRepository;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;
import com.notificaciones.notificacion_system_service.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class BatchIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private RunBatchUseCase runBatch;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void elBatchReprocesaLasNotificacionesElegibles() {
        // De arranque hay una FAILED con reintentos pendientes y otra PENDING.
        RunBatchUseCase.BatchLaunch launch = runBatch.run();
        assertThat(launch.jobExecutionId()).isNotNull();

        // El Job corre en segundo plano; esperamos a que ambas queden enviadas.
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> {
            assertThat(estado(1L)).isEqualTo(NotificationStatus.SENT);
            assertThat(estado(2L)).isEqualTo(NotificationStatus.SENT);
        });
    }

    private NotificationStatus estado(Long id) {
        return notificationRepository.findById(id).map(Notification::getStatus).orElse(null);
    }
}
