package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;

import java.util.List;
import java.util.function.Function;

public record PagedResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <D, R> PagedResponse<R> from(PagedResult<D> result, Function<D, R> mapper) {
        return new PagedResponse<>(
                result.content().stream().map(mapper).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages());
    }
}
