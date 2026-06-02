package com.notificaciones.notificacion_system_service.domain.service;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class RetryPolicyTest {

    private final RetryPolicy policy = new RetryPolicy(3, 2, 4);

    @Test
    void calculaElBackoffExponencial() {
        // 2º intento (tras 1 fallo) -> 2 min; 3º intento (tras 2 fallos) -> 8 min.
        assertThat(policy.nextDelay(1)).isEqualTo(Duration.ofMinutes(2));
        assertThat(policy.nextDelay(2)).isEqualTo(Duration.ofMinutes(8));
    }

    @Test
    void exponeElMaximoDeReintentos() {
        assertThat(policy.getMaxRetries()).isEqualTo(3);
    }
}
