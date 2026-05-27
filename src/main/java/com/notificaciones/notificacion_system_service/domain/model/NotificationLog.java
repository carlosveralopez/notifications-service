package com.notificaciones.notificacion_system_service.domain.model;

import java.time.LocalDateTime;

/**
 * Traza de un intento de envio. Se genera un registro por cada intento (incluidos los
 * reintentos del Batch) para tener el historial completo del ciclo de vida.
 */
public class NotificationLog {

    private final Long id;
    private final Long notificationId;
    private final NotificationStatus status;
    private final String errorMessage;
    private final LocalDateTime attemptedAt;

    public NotificationLog(Long id, Long notificationId, NotificationStatus status,
                           String errorMessage, LocalDateTime attemptedAt) {
        this.id = id;
        this.notificationId = notificationId;
        this.status = status;
        this.errorMessage = errorMessage;
        this.attemptedAt = attemptedAt;
    }

    public static NotificationLog de(Long notificationId, NotificationStatus status, String errorMessage) {
        return new NotificationLog(null, notificationId, status, errorMessage, LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public Long getNotificationId() {
        return notificationId;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public LocalDateTime getAttemptedAt() {
        return attemptedAt;
    }
}
