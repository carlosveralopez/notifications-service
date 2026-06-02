package com.notificaciones.notificacion_system_service.application.service;

import com.notificaciones.notificacion_system_service.application.port.in.DeliveryResult;
import com.notificaciones.notificacion_system_service.application.port.out.EmailDeliveryException;
import com.notificaciones.notificacion_system_service.application.port.out.EmailSender;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationLogRepository;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationRepository;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationResultPublisher;
import com.notificaciones.notificacion_system_service.application.port.out.RateLimiter;
import com.notificaciones.notificacion_system_service.application.port.out.TemplateRepository;
import com.notificaciones.notificacion_system_service.domain.model.Channel;
import com.notificaciones.notificacion_system_service.domain.model.Notification;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;
import com.notificaciones.notificacion_system_service.domain.model.Template;
import com.notificaciones.notificacion_system_service.domain.service.RetryPolicy;
import com.notificaciones.notificacion_system_service.domain.service.TemplateRenderer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationDispatcherTest {

    private NotificationRepository notificationRepository;
    private TemplateRepository templateRepository;
    private NotificationLogRepository logRepository;
    private EmailSender emailSender;
    private RateLimiter rateLimiter;
    private NotificationResultPublisher publisher;
    private NotificationDispatcher dispatcher;

    private final Template template = new Template(7L, "PEDIDO_CONFIRMADO", "Asunto {{nombre}}",
            "Hola {{nombre}}", LocalDateTime.now());

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        templateRepository = mock(TemplateRepository.class);
        logRepository = mock(NotificationLogRepository.class);
        emailSender = mock(EmailSender.class);
        rateLimiter = mock(RateLimiter.class);
        publisher = mock(NotificationResultPublisher.class);

        dispatcher = new NotificationDispatcher(notificationRepository, templateRepository,
                logRepository, emailSender, rateLimiter, publisher,
                new TemplateRenderer(), new RetryPolicy(3, 2, 4));

        when(templateRepository.findById(7L)).thenReturn(Optional.of(template));
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private Notification notificacion(int retryCount, Map<String, Object> payload) {
        Notification n = new Notification(1L, 101L, "marta@correo.com", 7L, payload,
                NotificationStatus.PENDING, Channel.EMAIL, retryCount, null, null, LocalDateTime.now());
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(n));
        return n;
    }

    @Test
    void envia_correctamente_y_publica_el_resultado() {
        Notification n = notificacion(0, Map.of("nombre", "Marta"));
        when(rateLimiter.tryAcquire(anyLong())).thenReturn(true);

        DeliveryResult result = dispatcher.process(1L);

        assertThat(result.outcome()).isEqualTo(DeliveryResult.Outcome.DELIVERED);
        assertThat(n.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(n.getSentAt()).isNotNull();
        verify(publisher).publish(n);
    }

    @Test
    void marca_failed_cuando_falta_una_clave_en_el_payload() {
        Notification n = notificacion(0, Map.of()); // falta "nombre"

        DeliveryResult result = dispatcher.process(1L);

        assertThat(result.outcome()).isEqualTo(DeliveryResult.Outcome.INVALID_PAYLOAD);
        assertThat(result.missingKeys()).containsExactly("nombre");
        assertThat(n.getStatus()).isEqualTo(NotificationStatus.FAILED);
        verify(emailSender, never()).send(any(), any());
        verify(publisher).publish(n);
    }

    @Test
    void marca_rate_limited_cuando_se_supera_el_limite() {
        Notification n = notificacion(0, Map.of("nombre", "Marta"));
        when(rateLimiter.tryAcquire(101L)).thenReturn(false);

        DeliveryResult result = dispatcher.process(1L);

        assertThat(result.outcome()).isEqualTo(DeliveryResult.Outcome.RATE_LIMITED);
        assertThat(n.getStatus()).isEqualTo(NotificationStatus.RATE_LIMITED);
        verify(emailSender, never()).send(any(), any());
        verify(publisher).publish(n);
    }

    @Test
    void ante_un_fallo_tecnico_programa_un_reintento_con_backoff() {
        Notification n = notificacion(0, Map.of("nombre", "Marta"));
        when(rateLimiter.tryAcquire(anyLong())).thenReturn(true);
        doThrow(new EmailDeliveryException("timeout")).when(emailSender).send(any(), any());

        DeliveryResult result = dispatcher.process(1L);

        assertThat(result.outcome()).isEqualTo(DeliveryResult.Outcome.RETRY_SCHEDULED);
        assertThat(n.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(n.getRetryCount()).isEqualTo(1);
        assertThat(n.getScheduledAt()).isAfter(LocalDateTime.now());
        // Aun no es un fallo definitivo: no se publica resultado.
        verify(publisher, never()).publish(any());
    }

    @Test
    void tras_el_tercer_fallo_queda_failed_definitivo_y_publica() {
        Notification n = notificacion(2, Map.of("nombre", "Marta")); // ya van 2 fallos
        doThrow(new EmailDeliveryException("timeout")).when(emailSender).send(any(), any());

        DeliveryResult result = dispatcher.process(1L);

        assertThat(result.outcome()).isEqualTo(DeliveryResult.Outcome.FAILED);
        assertThat(n.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(n.getRetryCount()).isEqualTo(3);
        assertThat(n.getScheduledAt()).isNull();
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(publisher).publish(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(NotificationStatus.FAILED);
    }
}
