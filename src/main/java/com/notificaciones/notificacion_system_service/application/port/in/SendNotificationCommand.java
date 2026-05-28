package com.notificaciones.notificacion_system_service.application.port.in;

import java.time.LocalDateTime;
import java.util.Map;

/**
 *  Solicitud de envio de notificacion, ya sea desde la API o un evento Kafka.
 *
 * @param eventId     identificador del evento de origen; sirve para la idempotencia. Puede ser null
 *                    cuando la petición llega por la API.
 */
public record SendNotificationCommand(

        String eventId,
        long userId,
        String email,
        String templateName,
        Map<String, Object> payload,
        LocalDateTime scheduledAt) {

    public boolean esInmediata() {

        return scheduledAt == null;
    }



}
