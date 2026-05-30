package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.email;

import com.notificaciones.notificacion_system_service.application.port.out.EmailDeliveryException;
import com.notificaciones.notificacion_system_service.application.port.out.EmailSender;
import com.notificaciones.notificacion_system_service.domain.service.RenderedEmail;
import com.notificaciones.notificacion_system_service.infrastructure.config.NotificationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Envio simulado: deja traza del email en el log en lugar de hablar con un SMTP real. Sustituir
 * esta clase por una basada en JavaMailSender no afecta al resto de la aplicacion, gracias al
 * puerto {@link EmailSender}.
 *
 * <p>La propiedad {@code notifications.email.failure-rate} permite forzar fallos tecnicos para
 * comprobar la politica de reintentos sin un servidor de correo.
 */
@Component
public class SimulatedEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(SimulatedEmailSender.class);

    private final double failureRate;

    public SimulatedEmailSender(NotificationProperties properties) {
        this.failureRate = properties.getEmail().getFailureRate();
    }

    @Override
    public void send(String to, RenderedEmail email) throws EmailDeliveryException {
        if (failureRate > 0 && ThreadLocalRandom.current().nextDouble() < failureRate) {
            throw new EmailDeliveryException("Tiempo de conexion agotado con el servidor de correo.");
        }
        log.info("[EMAIL] -> {} | asunto: {}", to, email.subject());
        log.debug("[EMAIL] cuerpo: {}", email.body());
    }
}
