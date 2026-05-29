package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence;

import com.notificaciones.notificacion_system_service.application.port.out.NotificationLogRepository;
import com.notificaciones.notificacion_system_service.domain.model.NotificationLog;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.jpa.NotificationLogJpaRepository;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.mapper.NotificationLogMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationLogPersistenceAdapter implements NotificationLogRepository {

    private final NotificationLogJpaRepository jpa;

    public NotificationLogPersistenceAdapter(NotificationLogJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public NotificationLog save(NotificationLog log) {
        return NotificationLogMapper.toDomain(jpa.save(NotificationLogMapper.toEntity(log)));
    }

    @Override
    public List<NotificationLog> findByNotificationId(Long notificationId) {
        return jpa.findByNotificationIdOrderByAttemptedAtAsc(notificationId).stream()
                .map(NotificationLogMapper::toDomain)
                .toList();
    }
}
