package com.notificaciones.notificacion_system_service.application.port.in;

import com.notificaciones.notificacion_system_service.domain.model.Notification;

public interface SendNotificationUseCase {

    /**
     * Envio inmediato. Procesa la notificació en el acto y devuelve su estado resultante.
     * Lanza las excepciones de domain (plantilla inexistente, payload incompleto, limite
     * superado) para que la capa de entrada las traduzca al codigo HTTP correspondiente
     */
    Notification sendImmediate(SendNotificationCommand command);

    /**
     * Envio programado. Persiste la notificacion en estado PENDING; sera el Batch quien la
     * envie cuando llegue su fecha.
     */
    Notification schedule(SendNotificationCommand command);
}
