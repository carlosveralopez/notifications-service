package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.jpa;

import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.TemplateEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TemplateJpaRepository extends JpaRepository<TemplateEntity, Long> {

    Optional<TemplateEntity> findByName(String name);

    Page<TemplateEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
