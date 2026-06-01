package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.Map;

public record ScheduleNotificationRequest(
        @NotNull @Positive Long userId,
        @NotBlank @Email String email,
        @NotBlank String templateName,
        Map<String, Object> payload,
        @NotNull LocalDateTime scheduledAt) {
}
