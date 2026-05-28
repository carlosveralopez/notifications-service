package com.notificaciones.notificacion_system_service.application.service;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.application.port.in.CreateTemplateCommand;
import com.notificaciones.notificacion_system_service.application.port.in.ManageTemplatesUseCase;
import com.notificaciones.notificacion_system_service.application.port.out.TemplateRepository;
import com.notificaciones.notificacion_system_service.domain.model.Template;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TemplateService implements ManageTemplatesUseCase {

    private final TemplateRepository templateRepository;

    public TemplateService(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    @Override
    @Transactional
    public Template create(CreateTemplateCommand command) {
        return templateRepository.save(
                Template.nueva(command.name(), command.subject(), command.body()));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Template> list(String nameFilter, int page, int size) {
        return templateRepository.search(nameFilter, page, size);
    }
}
