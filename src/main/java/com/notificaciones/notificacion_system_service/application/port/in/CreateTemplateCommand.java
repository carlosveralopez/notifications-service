package com.notificaciones.notificacion_system_service.application.port.in;

public record CreateTemplateCommand(String name, String subject, String body) {
}
