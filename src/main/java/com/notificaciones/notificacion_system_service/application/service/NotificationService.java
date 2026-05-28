package com.notificaciones.notificacion_system_service.application.service;

import com.notificaciones.notificacion_system_service.application.common.PagedResult;
import com.notificaciones.notificacion_system_service.application.port.in.DeliveryResult;
import com.notificaciones.notificacion_system_service.application.port.in.NotificationHistoryQuery;
import com.notificaciones.notificacion_system_service.application.port.in.NotificationView;
import com.notificaciones.notificacion_system_service.application.port.in.ProcessNotificationUseCase;
import com.notificaciones.notificacion_system_service.application.port.in.QueryNotificationsUseCase;
import com.notificaciones.notificacion_system_service.application.port.in.SendNotificationCommand;
import com.notificaciones.notificacion_system_service.application.port.in.SendNotificationUseCase;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationLogRepository;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationRepository;
import com.notificaciones.notificacion_system_service.application.port.out.TemplateRepository;
import com.notificaciones.notificacion_system_service.domain.exception.MissingPayloadKeysException;
import com.notificaciones.notificacion_system_service.domain.exception.NotificationNotFoundException;
import com.notificaciones.notificacion_system_service.domain.exception.RateLimitExceededException;
import com.notificaciones.notificacion_system_service.domain.exception.TemplateNotFoundException;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.domain.model.NotificationLog;
import com.notificaciones.notificacion_system_service.domain.model.Template;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService implements SendNotificationUseCase, QueryNotificationsUseCase {

    private final NotificationRepository notificationRepository;
    private final TemplateRepository templateRepository;
    private final NotificationLogRepository logRepository;
    private final ProcessNotificationUseCase processNotification;

    public NotificationService(NotificationRepository notificationRepository,
                               TemplateRepository templateRepository,
                               NotificationLogRepository logRepository,
                               ProcessNotificationUseCase processNotification) {
        this.notificationRepository = notificationRepository;
        this.templateRepository = templateRepository;
        this.logRepository = logRepository;
        this.processNotification = processNotification;
    }

    @Override
    @Transactional
    public Notification sendImmediate(SendNotificationCommand command) {
        Template template = resolverPlantilla(command.templateName());
        Notification notification = notificationRepository.save(
                Notification.crear(command.userId(), command.email(), template.getId(),
                        command.payload(), null));

        DeliveryResult result = processNotification.process(notification.getId());
        switch (result.outcome()) {
            case INVALID_PAYLOAD -> throw new MissingPayloadKeysException(result.missingKeys());
            case RATE_LIMITED -> throw new RateLimitExceededException(command.userId());
            default -> { /* SENT / FAILED / reintento: devolvemos el estado tal cual quedo */ }
        }
        // Recargamos para devolver la notificacion con el estado que dejo el dispatcher.
        return cargar(notification.getId());
    }

    @Override
    @Transactional
    public Notification schedule(SendNotificationCommand command) {
        Template template = resolverPlantilla(command.templateName());
        // El envio programado se persiste en PENDING; sera el Batch quien lo procese a su hora.
        return notificationRepository.save(
                Notification.crear(command.userId(), command.email(), template.getId(),
                        command.payload(), command.scheduledAt()));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<NotificationView> history(NotificationHistoryQuery query) {
        PagedResult<Notification> pagina = notificationRepository.search(query);
        // Cache local de nombres de plantilla para no repetir lecturas dentro de la pagina.
        Map<Long, String> nombres = new HashMap<>();
        return pagina.map(n -> toView(n, nombres));
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationView getById(Long notificationId) {
        Notification notification = cargar(notificationId);
        return toView(notification, new HashMap<>());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationLog> getLogs(Long notificationId) {
        cargar(notificationId); // valida existencia -> 404 si no esta
        return logRepository.findByNotificationId(notificationId);
    }

    private NotificationView toView(Notification n, Map<Long, String> cacheNombres) {
        String templateName = cacheNombres.computeIfAbsent(n.getTemplateId(),
                id -> templateRepository.findById(id).map(Template::getName).orElse(null));
        return new NotificationView(n.getId(), n.getUserId(), n.getEmail(), templateName,
                n.getStatus(), n.getRetryCount(), n.getSentAt(), n.getCreatedAt());
    }

    private Template resolverPlantilla(String name) {
        return templateRepository.findByName(name)
                .orElseThrow(() -> new TemplateNotFoundException(name));
    }

    private Notification cargar(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));
    }
}
