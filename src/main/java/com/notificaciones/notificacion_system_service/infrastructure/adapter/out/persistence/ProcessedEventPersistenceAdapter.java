package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence;

import com.notificaciones.notificacion_system_service.application.port.out.ProcessedEventStore;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.ProcessedEventEntity;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.jpa.ProcessedEventJpaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class ProcessedEventPersistenceAdapter implements ProcessedEventStore {

    private final ProcessedEventJpaRepository jpa;

    public ProcessedEventPersistenceAdapter(ProcessedEventJpaRepository jpa) {
        this.jpa = jpa;
    }

    /**
     * Se ejecuta en su propia transaccion para que el registro del evento no dependa del exito
     * del procesamiento posterior; la unicidad de la clave primaria descarta los duplicados.
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean markIfNew(String eventId) {
        if (jpa.existsById(eventId)) {
            return false;
        }
        try {
            ProcessedEventEntity entity = new ProcessedEventEntity();
            entity.setEventId(eventId);
            entity.setProcessedAt(LocalDateTime.now());
            jpa.saveAndFlush(entity);
            return true;
        } catch (DataIntegrityViolationException e) {
            // Otro consumidor lo inserto en paralelo: ya esta procesado.
            return false;
        }
    }
}
