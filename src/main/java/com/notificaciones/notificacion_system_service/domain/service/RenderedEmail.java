package com.notificaciones.notificacion_system_service.domain.service;

// Asunto y cuerpo ya resueltos, listos para enviar.
public record RenderedEmail(String subject, String body) {
}
