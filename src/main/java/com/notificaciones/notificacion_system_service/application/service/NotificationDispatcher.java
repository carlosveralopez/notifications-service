package com.notificaciones.notificacion_system_service.application.service;

import com.notificaciones.notificacion_system_service.application.port.in.DeliveryResult;
import com.notificaciones.notificacion_system_service.application.port.in.ProcessNotificationUseCase;
import com.notificaciones.notificacion_system_service.application.port.out.EmailDeliveryException;
import com.notificaciones.notificacion_system_service.application.port.out.EmailSender;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationLogRepository;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationRepository;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationResultPublisher;
import com.notificaciones.notificacion_system_service.application.port.out.RateLimiter;
import com.notificaciones.notificacion_system_service.application.port.out.TemplateRepository;
import com.notificaciones.notificacion_system_service.domain.exception.TemplateNotFoundException;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.domain.model.NotificationLog;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;
import com.notificaciones.notificacion_system_service.domain.model.Template;
import com.notificaciones.notificacion_system_service.domain.service.RenderedEmail;
import com.notificaciones.notificacion_system_service.domain.service.RetryPolicy;
import com.notificaciones.notificacion_system_service.domain.service.TemplateRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

// Aqui vive toda la logica de entrega. La idea es que API, Kafka y Batch pasen por el mismo sitio
// y nadie decida estados por su cuenta.
@Service
public class NotificationDispatcher implements ProcessNotificationUseCase {

    private static final Logger log = LoggerFactory.getLogger(NotificationDispatcher.class);

    private final NotificationRepository notificationRepository;
    private final TemplateRepository templateRepository;
    private final NotificationLogRepository logRepository;
    private final EmailSender emailSender;
    private final RateLimiter rateLimiter;
    private final NotificationResultPublisher resultPublisher;
    private final TemplateRenderer renderer;
    private final RetryPolicy retryPolicy;

    public NotificationDispatcher(NotificationRepository notificationRepository,
                                  TemplateRepository templateRepository,
                                  NotificationLogRepository logRepository,
                                  EmailSender emailSender,
                                  RateLimiter rateLimiter,
                                  NotificationResultPublisher resultPublisher,
                                  TemplateRenderer renderer,
                                  RetryPolicy retryPolicy) {
        this.notificationRepository = notificationRepository;
        this.templateRepository = templateRepository;
        this.logRepository = logRepository;
        this.emailSender = emailSender;
        this.rateLimiter = rateLimiter;
        this.resultPublisher = resultPublisher;
        this.renderer = renderer;
        this.retryPolicy = retryPolicy;
    }

    @Override
    @Transactional
    public DeliveryResult process(Long notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalStateException(
                        "La notificacion " + notificationId + " desaparecio antes de procesarla."));
        Template template = templateRepository.findById(n.getTemplateId())
                .orElseThrow(() -> new TemplateNotFoundException(String.valueOf(n.getTemplateId())));

        // Sin todas las claves del payload ni intentamos enviar: directo a FAILED.
        List<String> faltantes = renderer.clavesFaltantes(template, n.getPayload());
        if (!faltantes.isEmpty()) {
            n.marcarFalloDefinitivo();
            persistir(n, NotificationStatus.FAILED, "El payload no contiene las claves: " + String.join(", ", faltantes));
            resultPublisher.publish(n);
            return DeliveryResult.invalidPayload(faltantes);
        }

        // El rate limit solo aplica al primer envio. Los reintentos del Batch no consumen cuota.
        if (n.getRetryCount() == 0 && !rateLimiter.tryAcquire(n.getUserId())) {
            n.marcarLimitada();
            persistir(n, NotificationStatus.RATE_LIMITED, "El usuario ha superado el limite de emails permitidos por hora.");
            resultPublisher.publish(n);
            return DeliveryResult.rateLimited();
        }

        RenderedEmail email = renderer.render(template, n.getPayload());
        try {
            emailSender.send(n.getEmail(), email);
            n.marcarEnviada();
            persistir(n, NotificationStatus.SENT, null);
            resultPublisher.publish(n);
            log.info("Notificacion {} enviada a {}", n.getId(), n.getEmail());
            return DeliveryResult.delivered();
        } catch (EmailDeliveryException ex) {
            return manejarFallo(n, ex);
        }
    }

    private DeliveryResult manejarFallo(Notification n, EmailDeliveryException ex) {
        Duration espera = retryPolicy.nextDelay(n.getRetryCount() + 1);
        n.registrarFallo(LocalDateTime.now().plus(espera));
        logRepository.save(NotificationLog.de(n.getId(), NotificationStatus.FAILED, ex.getMessage()));

        // Si ya no quedan reintentos, se queda en FAILED y publicamos el resultado.
        if (!n.puedeReintentar(retryPolicy.getMaxRetries())) {
            n.marcarFalloDefinitivo();
            notificationRepository.save(n);
            resultPublisher.publish(n);
            log.warn("Notificacion {} FAILED definitivo tras {} intentos", n.getId(), n.getRetryCount());
            return DeliveryResult.failed();
        }

        notificationRepository.save(n);
        log.info("Notificacion {} fallo; reintento {} para {}", n.getId(), n.getRetryCount(), n.getScheduledAt());
        return DeliveryResult.retryScheduled();
    }

    private void persistir(Notification n, NotificationStatus status, String errorMessage) {
        notificationRepository.save(n);
        logRepository.save(NotificationLog.de(n.getId(), status, errorMessage));
    }
}
