package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto;

import com.notificaciones.notificacion_system_service.domain.model.Template;

import java.time.LocalDateTime;

public record TemplateResponse(Long id, String name, String subject, LocalDateTime createdAt) {

    public static TemplateResponse from(Template template) {
        return new TemplateResponse(template.getId(), template.getName(),
                template.getSubject(), template.getCreatedAt());
    }
}
