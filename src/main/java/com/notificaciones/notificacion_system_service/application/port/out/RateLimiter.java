package com.notificaciones.notificacion_system_service.application.port.out;

/**
 * Control de frecuencia de envio por usuario. La implementacion de produccion se apoya en Redis.
 */
public interface RateLimiter {

    /**
     * Intenta consumir un hueco de la ventana del usuario.
     *
     * @return {@code true} si el envio esta permitido; {@code false} si se ha superado el limite.
     */
    boolean tryAcquire(long userId);
}
