package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationResultPublisher;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.infrastructure.config.NotificationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publica el resultado del procesamiento en el topic de salida. La clave del mensaje es el
 * userId, lo que mantiene el orden por usuario dentro de una particion.
 */
@Component
public class KafkaNotificationResultPublisher implements NotificationResultPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaNotificationResultPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public KafkaNotificationResultPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                            ObjectMapper objectMapper,
                                            NotificationProperties properties) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = properties.getKafka().getOutboundTopic();
    }

    @Override
    public void publish(Notification notification) {
        NotificationResultEvent event = new NotificationResultEvent(
                notification.getId(),
                notification.getUserId(),
                notification.getStatus(),
                notification.getSentAt());
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, String.valueOf(notification.getUserId()), json);
            log.debug("Resultado de la notificacion {} publicado en {}", notification.getId(), topic);
        } catch (Exception e) {
            // No interrumpe el flujo principal: la notificacion ya tiene su estado en base de datos.
            log.error("No se pudo publicar el resultado de la notificacion {}", notification.getId(), e);
        }
    }
}
