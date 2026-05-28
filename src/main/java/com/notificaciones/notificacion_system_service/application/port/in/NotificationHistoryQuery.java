package com.notificaciones.notificacion_system_service.application.port.in;


import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;

import java.time.LocalDate;

/**
 * parámetros de busqueda de historial de notificaciones. Las fechas filtran sobre createdat.
 */
public record NotificationHistoryQuery(
        Long userId,
        NotificationStatus status,
        LocalDate from,
        LocalDate to,

        int page,
        int size,
        String sort,
        Direction direction) 
        {

    public enum Direction {ASC, DESC}

}
