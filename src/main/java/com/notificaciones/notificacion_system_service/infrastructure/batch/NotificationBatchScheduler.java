package com.notificaciones.notificacion_system_service.infrastructure.batch;

import com.notificaciones.notificacion_system_service.application.port.in.RunBatchUseCase;
import com.notificaciones.notificacion_system_service.domain.exception.BatchAlreadyRunningException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Dispara el Job de reproceso de forma programada (por defecto cada noche a las 02:00). Si ya hay
 * una ejecucion en marcha, simplemente lo omite.
 */
@Component
@Profile("!test")
public class NotificationBatchScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationBatchScheduler.class);

    private final RunBatchUseCase runBatch;

    public NotificationBatchScheduler(RunBatchUseCase runBatch) {
        this.runBatch = runBatch;
    }

    @Scheduled(cron = "${notifications.batch.cron:0 0 2 * * *}")
    public void ejecutarReproceso() {
        try {
            RunBatchUseCase.BatchLaunch launch = runBatch.run();
            log.info("Reproceso nocturno lanzado (ejecucion {})", launch.jobExecutionId());
        } catch (BatchAlreadyRunningException e) {
            log.info("Reproceso nocturno omitido: ya hay una ejecucion en curso");
        }
    }
}
