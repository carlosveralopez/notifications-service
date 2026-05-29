package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.application.port.in.NotificationHistoryQuery;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationRepository;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.NotificationEntity;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.jpa.NotificationJpaRepository;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.mapper.NotificationMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class NotificationPersistenceAdapter implements NotificationRepository {

    private final NotificationJpaRepository jpa;
    private final NotificationMapper mapper;

    public NotificationPersistenceAdapter(NotificationJpaRepository jpa, NotificationMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Notification save(Notification notification) {
        return mapper.toDomain(jpa.save(mapper.toEntity(notification)));
    }

    @Override
    public java.util.Optional<Notification> findById(Long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public PagedResult<Notification> search(NotificationHistoryQuery query) {
        Sort.Direction dir = query.direction() == NotificationHistoryQuery.Direction.ASC
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(query.page(), query.size(), Sort.by(dir, query.sort()));

        Page<NotificationEntity> resultado = jpa.findAll(NotificationSpecifications.fromQuery(query), pageable);
        return new PagedResult<>(
                resultado.map(mapper::toDomain).getContent(),
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages());
    }

    @Override
    public List<Notification> findElegiblesParaBatch(LocalDateTime ahora, int maxRetries) {
        return jpa.findElegibles(NotificationStatus.PENDING, NotificationStatus.FAILED, ahora, maxRetries)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
