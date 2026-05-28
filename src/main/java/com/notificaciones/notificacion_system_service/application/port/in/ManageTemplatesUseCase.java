package com.notificaciones.notificacion_system_service.application.port.in;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.domain.model.Template;

public interface ManageTemplatesUseCase {

    Template create(CreateTemplateCommand command);

    PagedResult<Template> list(String nameFilter, int page, int size);
}
