package com.notificaciones.notificacion_system_service.domain.exception;

public class TemplateNotFoundException extends RuntimeException {

    public TemplateNotFoundException(String name) {
        super("No se encontró ninguna plantilla con el nombre indicado.");
    }
}
