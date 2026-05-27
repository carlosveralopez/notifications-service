package com.notificaciones.notificacion_system_service.domain.service;

import java.time.Duration;

/**
 * Politica de reintentos con backoff exponencial.
 *
 * <p>Por defecto: hasta 3 intentos. El primero es inmediato; el segundo se programa 2 minutos
 * despues del fallo y el tercero 8 minutos despues. La progresion sigue 2 * 4^(intentosFallidos-1)
 * minutos, de modo que es facil ajustarla por configuracion sin tocar la regla.
 */
public class RetryPolicy {

    private final int maxRetries;
    private final long baseDelayMinutes;
    private final int multiplier;

    public RetryPolicy(int maxRetries, long baseDelayMinutes, int multiplier) {
        this.maxRetries = maxRetries;
        this.baseDelayMinutes = baseDelayMinutes;
        this.multiplier = multiplier;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    /**
     * Espera antes del siguiente intento en funcion del numero de intentos ya fallidos.
     *
     * @param failedAttempts intentos fallidos hasta el momento (1 tras el primer fallo)
     */
    public Duration nextDelay(int failedAttempts) {
        long factor = (long) Math.pow(multiplier, Math.max(0, failedAttempts - 1));
        return Duration.ofMinutes(baseDelayMinutes * factor);
    }
}
