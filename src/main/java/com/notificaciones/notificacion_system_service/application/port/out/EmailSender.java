package com.notificaciones.notificacion_system_service.application.port.out;

import com.notificaciones.notificacion_system_service.domain.service.RenderedEmail;

/**
 * Puerto de salida hacia el proveedor de correo. Una implementacion real hablaria con un
 * servidor SMTP; lo importante para el dominio es que un fallo tecnico se traduzca en
 * {@link EmailDeliveryException} para activar la politica de reintentos.
 */
public interface EmailSender {

    void send(String to, RenderedEmail email) throws EmailDeliveryException;
}
