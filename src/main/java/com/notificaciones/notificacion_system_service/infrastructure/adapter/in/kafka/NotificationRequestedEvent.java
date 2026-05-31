package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

// Evento que llega por notifications.send.requested.
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NotificationRequestedEvent(
        String eventId,
        long userId,
        String email,
        String templateName,
        Map<String, Object> payload,
        LocalDateTime scheduledAt) {
}
