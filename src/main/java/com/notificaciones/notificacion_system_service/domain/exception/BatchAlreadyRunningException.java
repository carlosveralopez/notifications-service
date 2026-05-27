package com.notificaciones.notificacion_system_service.domain.exception;

public class BatchAlreadyRunningException extends RuntimeException {

    public BatchAlreadyRunningException() {
        super("Ya existe un proceso de notificaciones en ejecución.");
    }
}
