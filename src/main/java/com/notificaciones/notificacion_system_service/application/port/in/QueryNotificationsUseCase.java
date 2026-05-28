package com.notificaciones.notificacion_system_service.application.port.in;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.domain.model.NotificationLog;

import java.util.List;

public interface QueryNotificationsUseCase {

    PagedResult<NotificationView> history(NotificationHistoryQuery query);

    NotificationView getById(Long notificationId);

    List<NotificationLog> getLogs(Long notificationId);
}
