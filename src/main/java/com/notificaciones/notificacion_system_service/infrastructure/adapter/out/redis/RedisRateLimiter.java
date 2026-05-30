package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.redis;

import com.notificaciones.notificacion_system_service.application.port.out.RateLimiter;
import com.notificaciones.notificacion_system_service.infrastructure.config.NotificationProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Rate limiting con Redis. Cada usuario tiene una clave contador con TTL igual a la ventana.
 * Al primer incremento se fija la expiracion, de modo que la ventana es deslizante por usuario.
 */
@Component
@Profile("!test")
public class RedisRateLimiter implements RateLimiter {

    private final StringRedisTemplate redis;
    private final NotificationProperties.RateLimit config;

    public RedisRateLimiter(StringRedisTemplate redis, NotificationProperties properties) {
        this.redis = redis;
        this.config = properties.getRateLimit();
    }

    @Override
    public boolean tryAcquire(long userId) {
        String key = config.getKeyPrefix() + userId;
        Long contador = redis.opsForValue().increment(key);
        // Solo ponemos el TTL en el primer incremento, asi arranca la ventana del usuario.
        if (contador != null && contador == 1L) {
            redis.expire(key, Duration.ofSeconds(config.getWindowSeconds()));
        }
        // Nota: si pasa el limite no devolvemos el hueco. Da igual, el contador caduca con el TTL.
        return contador != null && contador <= config.getMaxPerHour();
    }
}
