package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.mapper;

import com.notificaciones.notificacion_system_service.domain.model.Template;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.TemplateEntity;

public final class TemplateMapper {

    private TemplateMapper() {
    }

    public static Template toDomain(TemplateEntity entity) {
        return new Template(entity.getId(), entity.getName(), entity.getSubject(),
                entity.getBody(), entity.getCreatedAt());
    }

    public static TemplateEntity toEntity(Template template) {
        TemplateEntity entity = new TemplateEntity();
        entity.setId(template.getId());
        entity.setName(template.getName());
        entity.setSubject(template.getSubject());
        entity.setBody(template.getBody());
        entity.setCreatedAt(template.getCreatedAt());
        return entity;
    }
}
