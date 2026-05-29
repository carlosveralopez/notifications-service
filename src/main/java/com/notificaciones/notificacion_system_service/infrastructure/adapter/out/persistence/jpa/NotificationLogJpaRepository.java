package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.jpa;

import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.NotificationLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationLogJpaRepository extends JpaRepository<NotificationLogEntity, Long> {

    List<NotificationLogEntity> findByNotificationIdOrderByAttemptedAtAsc(Long notificationId);
}
