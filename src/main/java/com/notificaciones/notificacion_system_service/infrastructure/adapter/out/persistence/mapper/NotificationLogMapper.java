package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.mapper;

import com.notificaciones.notificacion_system_service.domain.model.NotificationLog;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.NotificationLogEntity;

public final class NotificationLogMapper {

    private NotificationLogMapper() {
    }

    public static NotificationLog toDomain(NotificationLogEntity entity) {
        return new NotificationLog(entity.getId(), entity.getNotificationId(), entity.getStatus(),
                entity.getErrorMessage(), entity.getAttemptedAt());
    }

    public static NotificationLogEntity toEntity(NotificationLog log) {
        NotificationLogEntity entity = new NotificationLogEntity();
        entity.setId(log.getId());
        entity.setNotificationId(log.getNotificationId());
        entity.setStatus(log.getStatus());
        entity.setErrorMessage(log.getErrorMessage());
        entity.setAttemptedAt(log.getAttemptedAt());
        return entity;
    }
}
