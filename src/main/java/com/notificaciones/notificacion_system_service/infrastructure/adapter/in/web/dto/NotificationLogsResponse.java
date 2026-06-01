package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto;

import com.notificaciones.notificacion_system_service.domain.model.NotificationLog;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;

import java.time.LocalDateTime;
import java.util.List;

public record NotificationLogsResponse(Long notificationId, NotificationStatus status, List<LogEntry> logs) {

    public record LogEntry(NotificationStatus status, String errorMessage, LocalDateTime attemptedAt) {

        static LogEntry from(NotificationLog log) {
            return new LogEntry(log.getStatus(), log.getErrorMessage(), log.getAttemptedAt());
        }
    }

    public static NotificationLogsResponse of(Long notificationId, NotificationStatus status,
                                              List<NotificationLog> logs) {
        return new NotificationLogsResponse(notificationId, status,
                logs.stream().map(LogEntry::from).toList());
    }
}
