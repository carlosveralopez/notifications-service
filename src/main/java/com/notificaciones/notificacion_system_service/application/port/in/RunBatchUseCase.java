package com.notificaciones.notificacion_system_service.application.port.in;

public interface RunBatchUseCase {

    /**
     * Lanza el Job de reproceso de notificaciones. Lanza
     * {@link com.notificaciones.notificacion_system_service.domain.exception.BatchAlreadyRunningException}
     * si ya hay una ejecucion en curso.
     */
    BatchLaunch run();

    record BatchLaunch(Long jobExecutionId, String status) {
    }
}
