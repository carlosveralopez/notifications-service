package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;

import java.time.LocalDateTime;

// Lo que publicamos en notifications.result.
@JsonInclude(JsonInclude.Include.NON_NULL)
public record NotificationResultEvent(
        Long notificationId,
        long userId,
        NotificationStatus status,
        LocalDateTime sentAt) {
}
