package com.notificaciones.notificacion_system_service.application.port.out;

import com.notificaciones.notificacion_system_service.domain.model.NotificationLog;

import java.util.List;

public interface NotificationLogRepository {

    NotificationLog save(NotificationLog log);

    List<NotificationLog> findByNotificationId(Long notificationId);
}
