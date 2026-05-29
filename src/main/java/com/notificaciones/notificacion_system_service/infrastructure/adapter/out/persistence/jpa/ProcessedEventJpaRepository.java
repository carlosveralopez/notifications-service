package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.jpa;

import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.ProcessedEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventJpaRepository extends JpaRepository<ProcessedEventEntity, String> {
}
