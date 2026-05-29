package com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.application.port.out.TemplateRepository;
import com.notificaciones.notificacion_system_service.domain.model.Template;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.entity.TemplateEntity;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.jpa.TemplateJpaRepository;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.out.persistence.mapper.TemplateMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class TemplatePersistenceAdapter implements TemplateRepository {

    private final TemplateJpaRepository jpa;

    public TemplatePersistenceAdapter(TemplateJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Template save(Template template) {
        return TemplateMapper.toDomain(jpa.save(TemplateMapper.toEntity(template)));
    }

    @Override
    public Optional<Template> findById(Long id) {
        return jpa.findById(id).map(TemplateMapper::toDomain);
    }

    @Override
    public Optional<Template> findByName(String name) {
        return jpa.findByName(name).map(TemplateMapper::toDomain);
    }

    @Override
    public PagedResult<Template> search(String nameFilter, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        String filtro = nameFilter == null ? "" : nameFilter;
        Page<TemplateEntity> resultado = jpa.findByNameContainingIgnoreCase(filtro, pageable);
        return new PagedResult<>(
                resultado.map(TemplateMapper::toDomain).getContent(),
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages());
    }
}
