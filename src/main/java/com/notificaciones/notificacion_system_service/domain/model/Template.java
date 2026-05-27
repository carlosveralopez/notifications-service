package com.notificaciones.notificacion_system_service.domain.model;

import java.time.LocalDateTime;

/**
 * Plantilla de email. El cuerpo contiene marcadores con el formato {{clave}} que se
 * resuelven con el payload de cada notificacion.
 */
public class Template {

    private final Long id;
    private final String name;
    private final String subject;
    private final String body;
    private final LocalDateTime createdAt;

    public Template(Long id, String name, String subject, String body, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.subject = subject;
        this.body = body;
        this.createdAt = createdAt;
    }

    public static Template nueva(String name, String subject, String body) {
        return new Template(null, name, subject, body, LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
