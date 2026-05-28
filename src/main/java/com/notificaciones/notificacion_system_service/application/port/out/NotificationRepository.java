package com.notificaciones.notificacion_system_service.application.port.out;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.application.port.in.NotificationHistoryQuery;
import com.notificaciones.notificacion_system_service.domain.model.Notification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository {

    Notification save(Notification notification);

    Optional<Notification> findById(Long id);

    PagedResult<Notification> search(NotificationHistoryQuery query);

    /**
     * Notificaciones que el Batch debe reprocesar: pendientes cuya fecha programada ya ha
     * llegado, o fallidas que aun tienen reintentos disponibles y cuyo backoff ha vencido.
     */
    List<Notification> findElegiblesParaBatch(LocalDateTime ahora, int maxRetries);
}
