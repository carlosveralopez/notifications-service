package com.notificaciones.notificacion_system_service.application.common;

import java.util.List;

import java.util.function.Function;

// Pagina propia para no arrastrar el Page de Spring Data hasta dominio/aplicacion.
public record PagedResult<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public <R> PagedResult<R> map(Function<T, R> mapper) {

        return new PagedResult<>(content.stream().map(mapper).toList(), page, size, totalElements, totalPages);
    }

}
