package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto;

import com.notificaciones.notificacion_system_service.application.port.in.NotificationView;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;

import java.time.LocalDateTime;

public record NotificationSummaryResponse(
        Long notificationId,
        long userId,
        String email,
        String templateName,
        NotificationStatus status,
        int retryCount,
        LocalDateTime sentAt,
        LocalDateTime createdAt) {

    public static NotificationSummaryResponse from(NotificationView view) {
        return new NotificationSummaryResponse(view.notificationId(), view.userId(), view.email(),
                view.templateName(), view.status(), view.retryCount(), view.sentAt(), view.createdAt());
    }
}
