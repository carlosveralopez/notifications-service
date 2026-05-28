package com.notificaciones.notificacion_system_service.application.port.out;

/**
 * Fallo tecnico al entregar un email (timeout, rechazo del servidor, etc.). Es recuperable:
 * dispara el mecanismo de reintentos con backoff.
 */
public class EmailDeliveryException extends RuntimeException {

    public EmailDeliveryException(String message) {
        super(message);
    }

    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
