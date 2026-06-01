package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web;

import com.notificaciones.notificacion_system_service.application.port.in.RunBatchUseCase;
import com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web.dto.BatchRunResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/batch")
@Tag(name = "Batch", description = "Ejecucion del proceso de reproceso de notificaciones")
public class BatchController {

    private final RunBatchUseCase runBatch;

    public BatchController(RunBatchUseCase runBatch) {
        this.runBatch = runBatch;
    }

    @PostMapping("/notifications/run")
    @Operation(summary = "Lanza manualmente el Job Batch de notificaciones")
    public BatchRunResponse run() {
        RunBatchUseCase.BatchLaunch launch = runBatch.run();
        return new BatchRunResponse(launch.jobExecutionId(), launch.status());
    }
}
