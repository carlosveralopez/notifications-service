package com.notificaciones.notificacion_system_service.domain.exception;


public class NotificationNotFoundException extends RuntimeException {


    public NotificationNotFoundException(Long id) {
        super("No se encontró la notificación solicitada.");


        
    }
}
