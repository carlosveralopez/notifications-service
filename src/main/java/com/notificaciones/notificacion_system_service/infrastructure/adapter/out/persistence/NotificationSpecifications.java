package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence;

import com.notificaciones.notificacion_system_service.application.port.in.NotificationHistoryQuery;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.NotificationEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;

/**
 * Construye el filtro dinamico del historial a partir de los criterios recibidos. Solo se aplican
 * los campos informados, de modo que la consulta sin filtros devuelve todo el historial.
 */
final class NotificationSpecifications {

    private NotificationSpecifications() {
    }

    static Specification<NotificationEntity> fromQuery(NotificationHistoryQuery query) {
        return (root, cq, cb) -> {
            List<Predicate> predicados = new ArrayList<>();
            if (query.userId() != null) {
                predicados.add(cb.equal(root.get("userId"), query.userId()));
            }
            if (query.status() != null) {
                predicados.add(cb.equal(root.get("status"), query.status()));
            }
            if (query.from() != null) {
                predicados.add(cb.greaterThanOrEqualTo(root.get("createdAt"), query.from().atStartOfDay()));
            }
            if (query.to() != null) {
                // 'to' es inclusivo hasta el final del dia indicado.
                predicados.add(cb.lessThanOrEqualTo(root.get("createdAt"), query.to().atTime(LocalTime.MAX)));
            }
            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }
}
