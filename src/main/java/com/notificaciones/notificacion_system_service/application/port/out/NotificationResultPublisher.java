package com.notificaciones.notificacion_system_service.application.port.out;

import com.notificaciones.notificacion_system_service.domain.model.Notification;

/**
 * Publica el resultado del procesamiento de una notificacion para que otros sistemas reaccionen.
 * Se invoca en envios exitosos (SENT), fallos definitivos (FAILED) y limitaciones (RATE_LIMITED).
 */
public interface NotificationResultPublisher {

    void publish(Notification notification);
}
