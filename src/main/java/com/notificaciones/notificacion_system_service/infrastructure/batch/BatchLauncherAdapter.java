package com.notificaciones.notificacion_system_service.infrastructure.batch;

import com.notificaciones.notificacion_system_service.application.port.in.RunBatchUseCase;
import com.notificaciones.notificacion_system_service.domain.exception.BatchAlreadyRunningException;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Lanza el Job Batch de notificaciones. Antes de arrancar comprueba que no haya otra ejecucion
 * en curso, de modo que el endpoint pueda responder 409 en ese caso.
 */
@Component
public class BatchLauncherAdapter implements RunBatchUseCase {

    private final JobLauncher jobLauncher;
    private final Job notificationsRetryJob;
    private final JobExplorer jobExplorer;

    public BatchLauncherAdapter(@Qualifier("notificationsJobLauncher") JobLauncher jobLauncher,
                                Job notificationsRetryJob,
                                JobExplorer jobExplorer) {
        this.jobLauncher = jobLauncher;
        this.notificationsRetryJob = notificationsRetryJob;
        this.jobExplorer = jobExplorer;
    }

    @Override
    public BatchLaunch run() {
        if (!jobExplorer.findRunningJobExecutions(NotificationBatchConfig.JOB_NAME).isEmpty()) {
            throw new BatchAlreadyRunningException();
        }
        JobParameters parameters = new JobParametersBuilder()
                .addLong("launchedAt", System.currentTimeMillis())
                .toJobParameters();
        try {
            JobExecution execution = jobLauncher.run(notificationsRetryJob, parameters);
            return new BatchLaunch(execution.getId(), execution.getStatus().name());
        } catch (org.springframework.batch.core.repository.JobExecutionAlreadyRunningException e) {
            throw new BatchAlreadyRunningException();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo lanzar el Job de notificaciones", e);
        }
    }
}
