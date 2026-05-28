package com.notificaciones.notificacion_system_service.application.port.out;

/**
 * Registro de eventos Kafka ya procesados, para garantizar idempotencia frente a entregas
 * duplicadas del mismo {@code eventId}.
 */
public interface ProcessedEventStore {

    /**
     * Marca el evento como procesado de forma atomica.
     *
     * @return {@code true} si el evento es nuevo (debe procesarse); {@code false} si ya existia.
     */
    boolean markIfNew(String eventId);
}
