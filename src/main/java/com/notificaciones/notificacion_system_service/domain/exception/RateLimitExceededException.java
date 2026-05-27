package com.notificaciones.notificacion_system_service.domain.exception;

public class RateLimitExceededException extends RuntimeException {

    private final long userId;

    public RateLimitExceededException(long userId) {
        super("El usuario ha superado el límite de emails permitidos por hora.");
        this.userId = userId;
    }

    public long getUserId() {
        return userId;
    }
}
