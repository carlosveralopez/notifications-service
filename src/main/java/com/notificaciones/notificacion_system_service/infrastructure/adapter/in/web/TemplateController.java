package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.application.port.in.CreateTemplateCommand;
import com.notificaciones.notificacion_system_service.application.port.in.ManageTemplatesUseCase;
import com.notificaciones.notificacion_system_service.domain.model.Template;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.CreateTemplateRequest;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.PagedResponse;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.TemplateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/templates")
@Tag(name = "Plantillas", description = "Gestion de plantillas de email")
public class TemplateController {

    private final ManageTemplatesUseCase manageTemplates;

    public TemplateController(ManageTemplatesUseCase manageTemplates) {
        this.manageTemplates = manageTemplates;
    }

    @PostMapping
    @Operation(summary = "Crear plantilla")
    public ResponseEntity<TemplateResponse> create(@Valid @RequestBody CreateTemplateRequest request) {
        Template creada = manageTemplates.create(
                new CreateTemplateCommand(request.name(), request.subject(), request.body()));
        return ResponseEntity.status(HttpStatus.CREATED).body(TemplateResponse.from(creada));
    }

    @GetMapping
    @Operation(summary = "Listar plantillas con filtro por nombre y paginacion")
    public PagedResponse<TemplateResponse> list(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PagedResult<Template> resultado = manageTemplates.list(name, page, size);
        return PagedResponse.from(resultado, TemplateResponse::from);
    }
}
