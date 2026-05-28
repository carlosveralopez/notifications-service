package com.notificaciones.notificacion_system_service.application.port.out;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.domain.model.Template;

import java.util.Optional;

public interface TemplateRepository {

    Template save(Template template);

    Optional<Template> findById(Long id);

    Optional<Template> findByName(String name);

    PagedResult<Template> search(String nameFilter, int page, int size);
}
