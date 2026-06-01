package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto;

import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;

import java.time.LocalDateTime;

public record ScheduleNotificationResponse(Long notificationId, NotificationStatus status,
                                           LocalDateTime scheduledAt) {
}
