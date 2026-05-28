package com.notificaciones.notificacion_system_service.application.port.in;

import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;

import java.time.LocalDateTime;

/**
 * Proyeccion de lectura de una notificacion, con el nombre de la plantilla ya resuelto para las
 * consultas del historial.
 */
public record NotificationView(
        Long notificationId,
        long userId,
        String email,
        String templateName,
        NotificationStatus status,
        int retryCount,
        LocalDateTime sentAt,
        LocalDateTime createdAt) {
}
