package com.notificaciones.notificacion_system_service.infrastructure.batch;

import com.notificaciones.notificacion_system_service.application.port.in.DeliveryResult;
import com.notificaciones.notificacion_system_service.application.port.in.ProcessNotificationUseCase;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationRepository;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.infrastructure.config.NotificationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Job de reproceso de notificaciones. Lee por chunks (10 por defecto) las notificaciones
 * elegibles, intenta enviarlas reutilizando la logica del dispatcher y deja traza del avance.
 */
@Configuration
public class NotificationBatchConfig {

    public static final String JOB_NAME = "notificationsRetryJob";
    private static final Logger log = LoggerFactory.getLogger(NotificationBatchConfig.class);

    @Bean
    public Job notificationsRetryJob(JobRepository jobRepository, Step notificationsRetryStep) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .start(notificationsRetryStep)
                .build();
    }

    @Bean
    public Step notificationsRetryStep(JobRepository jobRepository,
                                       PlatformTransactionManager transactionManager,
                                       ItemReader<Long> notificationReader,
                                       ItemProcessor<Long, DeliveryResult> notificationProcessor,
                                       ItemWriter<DeliveryResult> notificationWriter,
                                       NotificationProperties properties) {
        return new StepBuilder("notificationsRetryStep", jobRepository)
                .<Long, DeliveryResult>chunk(properties.getRetry().getChunkSize(), transactionManager)
                .reader(notificationReader)
                .processor(notificationProcessor)
                .writer(notificationWriter)
                .build();
    }

    /**
     * Toma una instantanea de los ids elegibles al iniciar el step. Se trabaja con ids y no con
     * entidades para que cada notificacion se recargue dentro de la transaccion del dispatcher.
     */
    @Bean
    @StepScope
    public ItemReader<Long> notificationReader(NotificationRepository notificationRepository,
                                               NotificationProperties properties) {
        List<Long> ids = notificationRepository
                .findElegiblesParaBatch(LocalDateTime.now(), properties.getRetry().getMaxAttempts())
                .stream()
                .map(Notification::getId)
                .toList();
        log.info("Batch: {} notificaciones elegibles para reproceso", ids.size());
        return new ListItemReader<>(ids);
    }

    @Bean
    public ItemProcessor<Long, DeliveryResult> notificationProcessor(ProcessNotificationUseCase processNotification) {
        return processNotification::process;
    }

    @Bean
    public ItemWriter<DeliveryResult> notificationWriter() {
        return chunk -> log.info("Batch: chunk de {} notificaciones procesado", chunk.size());
    }

    /**
     * JobLauncher asincrono: el endpoint puede devolver el id de ejecucion sin bloquear mientras
     * el Job avanza en segundo plano.
     */
    @Bean
    public JobLauncher notificationsJobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        launcher.setTaskExecutor(new SimpleAsyncTaskExecutor("batch-"));
        launcher.afterPropertiesSet();
        return launcher;
    }
}
