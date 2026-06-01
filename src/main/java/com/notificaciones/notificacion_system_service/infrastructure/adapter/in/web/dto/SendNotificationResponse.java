package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto;

import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;

public record SendNotificationResponse(Long notificationId, NotificationStatus status) {
}
