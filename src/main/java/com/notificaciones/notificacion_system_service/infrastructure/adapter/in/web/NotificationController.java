package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.application.port.in.NotificationHistoryQuery;
import com.notificaciones.notificacion_system_service.application.port.in.NotificationView;
import com.notificaciones.notificacion_system_service.application.port.in.QueryNotificationsUseCase;
import com.notificaciones.notificacion_system_service.application.port.in.SendNotificationCommand;
import com.notificaciones.notificacion_system_service.application.port.in.SendNotificationUseCase;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.NotificationLogsResponse;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.NotificationSummaryResponse;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.PagedResponse;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.ScheduleNotificationRequest;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.ScheduleNotificationResponse;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.SendNotificationRequest;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.SendNotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Set;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notificaciones", description = "Envio y consulta de notificaciones")
public class NotificationController {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> CAMPOS_ORDENABLES = Set.of("createdAt", "sentAt", "status");

    private final SendNotificationUseCase sendNotification;
    private final QueryNotificationsUseCase queryNotifications;

    public NotificationController(SendNotificationUseCase sendNotification,
                                  QueryNotificationsUseCase queryNotifications) {
        this.sendNotification = sendNotification;
        this.queryNotifications = queryNotifications;
    }

    @PostMapping("/send")
    @Operation(summary = "Envio inmediato de una notificacion")
    public ResponseEntity<SendNotificationResponse> send(@Valid @RequestBody SendNotificationRequest request) {
        Notification notification = sendNotification.sendImmediate(new SendNotificationCommand(
                null, request.userId(), request.email(), request.templateName(), request.payload(), null));
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new SendNotificationResponse(notification.getId(), notification.getStatus()));
    }

    @PostMapping("/schedule")
    @Operation(summary = "Envio programado de una notificacion")
    public ResponseEntity<ScheduleNotificationResponse> schedule(
            @Valid @RequestBody ScheduleNotificationRequest request) {
        Notification notification = sendNotification.schedule(new SendNotificationCommand(
                null, request.userId(), request.email(), request.templateName(),
                request.payload(), request.scheduledAt()));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ScheduleNotificationResponse(
                notification.getId(), notification.getStatus(), notification.getScheduledAt()));
    }

    @GetMapping
    @Operation(summary = "Historial de notificaciones con filtros, orden y paginacion")
    public PagedResponse<NotificationSummaryResponse> history(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) NotificationStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "DESC") String direction) {

        int sizeSeguro = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String campoOrden = CAMPOS_ORDENABLES.contains(sort) ? sort : "createdAt";
        NotificationHistoryQuery.Direction dir = "ASC".equalsIgnoreCase(direction)
                ? NotificationHistoryQuery.Direction.ASC : NotificationHistoryQuery.Direction.DESC;

        NotificationHistoryQuery query = new NotificationHistoryQuery(
                userId, status, from, to, Math.max(page, 0), sizeSeguro, campoOrden, dir);
        PagedResult<NotificationView> resultado = queryNotifications.history(query);
        return PagedResponse.from(resultado, NotificationSummaryResponse::from);
    }

    @GetMapping("/{notificationId}/logs")
    @Operation(summary = "Detalle y trazas de intentos de una notificacion")
    public NotificationLogsResponse logs(@PathVariable Long notificationId) {
        NotificationView vista = queryNotifications.getById(notificationId);
        return NotificationLogsResponse.of(notificationId, vista.status(),
                queryNotifications.getLogs(notificationId));
    }
}
