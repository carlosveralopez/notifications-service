package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTemplateRequest(
        @NotBlank(message = "El nombre de la plantilla es obligatorio")
        String name,
        @NotBlank(message = "El asunto es obligatorio")
        String subject,
        @NotBlank(message = "El cuerpo es obligatorio")
        String body) {
}
