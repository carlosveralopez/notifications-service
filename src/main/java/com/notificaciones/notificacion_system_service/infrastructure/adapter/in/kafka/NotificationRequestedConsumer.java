package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notificaciones.notificacion_system_service.application.port.in.SendNotificationCommand;
import com.notificaciones.notificacion_system_service.application.port.in.SendNotificationUseCase;
import com.notificaciones.notificacion_system_service.application.port.out.ProcessedEventStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consume las solicitudes de envio publicadas por sistemas externos. Garantiza idempotencia:
 * un mismo {@code eventId} solo genera una notificacion aunque el evento se reciba varias veces.
 */
@Component
public class NotificationRequestedConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationRequestedConsumer.class);

    private final SendNotificationUseCase sendNotification;
    private final ProcessedEventStore processedEvents;
    private final ObjectMapper objectMapper;

    public NotificationRequestedConsumer(SendNotificationUseCase sendNotification,
                                         ProcessedEventStore processedEvents,
                                         ObjectMapper objectMapper) {
        this.sendNotification = sendNotification;
        this.processedEvents = processedEvents;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "${notifications.kafka.inbound-topic:notifications.send.requested}",
            groupId = "${spring.kafka.consumer.group-id:notification-service}")
    public void onMessage(String mensaje) {
        NotificationRequestedEvent event;
        try {
            event = objectMapper.readValue(mensaje, NotificationRequestedEvent.class);
        } catch (Exception e) {
            log.error("Evento descartado: no se pudo deserializar [{}]", mensaje, e);
            return;
        }

        if (event.eventId() != null && !processedEvents.markIfNew(event.eventId())) {
            log.info("Evento {} ya procesado anteriormente; se ignora (idempotencia)", event.eventId());
            return;
        }

        SendNotificationCommand command = new SendNotificationCommand(
                event.eventId(), event.userId(), event.email(), event.templateName(),
                event.payload(), event.scheduledAt());

        try {
            if (command.esInmediata()) {
                sendNotification.sendImmediate(command);
            } else {
                sendNotification.schedule(command);
            }
        } catch (RuntimeException e) {
            // El estado resultante (FAILED / RATE_LIMITED) ya quedo persistido y publicado por el
            // dispatcher; aqui solo se deja constancia para no detener el consumo del topic.
            log.warn("Procesamiento del evento {} finalizo con incidencia: {}",
                    event.eventId(), e.getMessage());
        }
    }
}
