package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.redis;

import com.notificaciones.notificacion_system_service.application.port.out.RateLimiter;
import com.notificaciones.notificacion_system_service.infrastructure.config.NotificationProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementacion en memoria del rate limiter, activa solo en el perfil de test para no exigir un
 * Redis real durante la ejecucion de la suite. Reproduce la misma semantica de ventana y limite.
 */
@Component
@Profile("test")
public class InMemoryRateLimiter implements RateLimiter {

    private final NotificationProperties.RateLimit config;
    private final Map<Long, Ventana> ventanas = new ConcurrentHashMap<>();

    public InMemoryRateLimiter(NotificationProperties properties) {
        this.config = properties.getRateLimit();
    }

    @Override
    public synchronized boolean tryAcquire(long userId) {
        Duration ventana = Duration.ofSeconds(config.getWindowSeconds());
        Ventana actual = ventanas.get(userId);
        Instant ahora = Instant.now();
        if (actual == null || actual.expira().isBefore(ahora)) {
            actual = new Ventana(0, ahora.plus(ventana));
        }
        int nuevoConteo = actual.conteo() + 1;
        ventanas.put(userId, new Ventana(nuevoConteo, actual.expira()));
        return nuevoConteo <= config.getMaxPerHour();
    }

    private record Ventana(int conteo, Instant expira) {
    }
}
