package com.notificaciones.notificacion_system_service.application.port.in;

import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;

import java.util.List;

/**
 * Resultado de intentar entregar una notificacion.
 *
 * @param outcome     desenlace fino del intento, util para que la capa de entrada decida el
 *                    codigo HTTP (p.ej. INVALID_PAYLOAD -> 400, RATE_LIMITED -> 429).
 * @param missingKeys claves ausentes cuando el desenlace es INVALID_PAYLOAD.
 */
public record DeliveryResult(NotificationStatus status, Outcome outcome, List<String> missingKeys) {

    public enum Outcome {
        DELIVERED,
        INVALID_PAYLOAD,
        RATE_LIMITED,
        RETRY_SCHEDULED,
        FAILED
    }

    public static DeliveryResult delivered() {

        return new DeliveryResult( NotificationStatus.SENT , Outcome.DELIVERED, List.of() );
    }

    
    public static DeliveryResult invalidPayload(List<String> missingKeys) {

        return new DeliveryResult(NotificationStatus.FAILED, Outcome.INVALID_PAYLOAD, missingKeys);
    }


    public static DeliveryResult rateLimited() {

        return new DeliveryResult(NotificationStatus.RATE_LIMITED , Outcome.RATE_LIMITED , List.of());
    }




    public static DeliveryResult retryScheduled() {

        return new DeliveryResult(NotificationStatus.FAILED , Outcome.RETRY_SCHEDULED, List.of()) ;
    }

    public static DeliveryResult failed() {

        return new DeliveryResult(NotificationStatus.FAILED , Outcome.FAILED, List.of());
    
    
    
    }




}
