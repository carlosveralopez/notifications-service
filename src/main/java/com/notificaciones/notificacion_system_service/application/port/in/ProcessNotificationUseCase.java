package com.notificaciones.notificacion_system_service.application.port.in;


public interface ProcessNotificationUseCase {

    DeliveryResult process(Long notificationId);
}
