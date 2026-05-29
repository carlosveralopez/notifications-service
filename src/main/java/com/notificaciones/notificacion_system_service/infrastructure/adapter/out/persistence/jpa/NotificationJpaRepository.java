package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.jpa;

import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationJpaRepository
        extends JpaRepository<NotificationEntity, Long>, JpaSpecificationExecutor<NotificationEntity> {

    /**
     * Candidatas a reproceso por el Batch: pendientes cuya hora ya llego y fallidas que aun
     * tienen reintentos y cuyo backoff ha vencido.
     */
    @Query("""
            select n from NotificationEntity n
            where (n.status = :pending and (n.scheduledAt is null or n.scheduledAt <= :now))
               or (n.status = :failed and n.retryCount < :maxRetries
                    and (n.scheduledAt is null or n.scheduledAt <= :now))
            order by n.createdAt asc
            """)
    List<NotificationEntity> findElegibles(@Param("pending") NotificationStatus pending,
                                           @Param("failed") NotificationStatus failed,
                                           @Param("now") LocalDateTime now,
                                           @Param("maxRetries") int maxRetries);
}
