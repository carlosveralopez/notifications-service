package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.NotificationEntity;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;

// Dominio <-> entidad JPA. El payload se guarda como JSON en una columna de texto (mas portable).
@Component
public class NotificationMapper {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;

    public NotificationMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Notification toDomain(NotificationEntity entity) {
        return new Notification(
                entity.getId(),
                entity.getUserId(),
                entity.getEmail(),
                entity.getTemplateId(),
                leerPayload(entity.getPayload()),
                entity.getStatus(),
                entity.getChannel(),
                entity.getRetryCount(),
                entity.getScheduledAt(),
                entity.getSentAt(),
                entity.getCreatedAt());
    }

    public NotificationEntity toEntity(Notification notification) {
        NotificationEntity entity = new NotificationEntity();
        entity.setId(notification.getId());
        entity.setUserId(notification.getUserId());
        entity.setEmail(notification.getEmail());
        entity.setTemplateId(notification.getTemplateId());
        entity.setPayload(escribirPayload(notification.getPayload()));
        entity.setStatus(notification.getStatus());
        entity.setChannel(notification.getChannel());
        entity.setRetryCount(notification.getRetryCount());
        entity.setScheduledAt(notification.getScheduledAt());
        entity.setSentAt(notification.getSentAt());
        entity.setCreatedAt(notification.getCreatedAt());
        return entity;
    }

    private Map<String, Object> leerPayload(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, MAP_TYPE);
        } catch (Exception e) {
            throw new IllegalStateException("Payload almacenado no es un JSON valido", e);
        }
    }

    private String escribirPayload(Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo serializar el payload", e);
        }
    }
}
