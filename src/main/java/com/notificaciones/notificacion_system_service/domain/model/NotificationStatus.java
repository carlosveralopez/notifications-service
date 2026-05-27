package com.notificaciones.notificacion_system_service.domain.model;

/**
 * Estados por los que puede pasar una notificacion a lo largo de su ciclo de vida.
 */
public enum NotificationStatus {
    PENDING,
    SENT,
    FAILED,
    RATE_LIMITED
}
