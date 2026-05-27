package com.notificaciones.notificacion_system_service.domain.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

/**
 * Notificacion de email. Es el agregado central del dominio: concentra las transiciones
 * de estado validas para que ningun adaptador pueda dejar el registro en un estado
 * inconsistente.
 */
public class Notification {

    private Long id;
    private final long userId;
    private final String email;
    private final Long templateId;
    private final Map<String, Object> payload;
    private NotificationStatus status;
    private final Channel channel;
    private int retryCount;
    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private final LocalDateTime createdAt;

    public Notification(Long id, long userId, String email, Long templateId,
                        Map<String, Object> payload, NotificationStatus status, Channel channel,
                        int retryCount, LocalDateTime scheduledAt, LocalDateTime sentAt,
                        LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.email = email;
        this.templateId = templateId;
        this.payload = payload == null ? Collections.emptyMap() : payload;
        this.status = status;
        this.channel = channel;
        this.retryCount = retryCount;
        this.scheduledAt = scheduledAt;
        this.sentAt = sentAt;
        this.createdAt = createdAt;
    }

    /**
     * Crea una notificacion nueva en estado PENDING. Si scheduledAt es nulo el envio es
     * inmediato; en caso contrario quedara a la espera de que el Batch la procese.
     */
    public static Notification crear(long userId, String email, Long templateId,
                                     Map<String, Object> payload, LocalDateTime scheduledAt) {
        return new Notification(null, userId, email, templateId, payload,
                NotificationStatus.PENDING, Channel.EMAIL, 0, scheduledAt, null,
                LocalDateTime.now());
    }

    public boolean esProgramada() {
        return scheduledAt != null && scheduledAt.isAfter(LocalDateTime.now());
    }

    public void marcarEnviada() {
        this.status = NotificationStatus.SENT;
        this.sentAt = LocalDateTime.now();
        this.scheduledAt = null;
    }

    public void marcarLimitada() {
        this.status = NotificationStatus.RATE_LIMITED;
    }

    /**
     * Registra un intento fallido. Mientras queden reintentos disponibles la notificacion
     * permanece en FAILED con una nueva fecha programada (backoff). Cuando se agotan, queda
     * en FAILED de forma definitiva.
     */
    public void registrarFallo(LocalDateTime proximoIntento) {
        this.retryCount++;
        this.status = NotificationStatus.FAILED;
        this.scheduledAt = proximoIntento;
    }

    public void marcarFalloDefinitivo() {
        this.status = NotificationStatus.FAILED;
        this.scheduledAt = null;
    }

    public boolean puedeReintentar(int maxReintentos) {
        return retryCount < maxReintentos;
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public Channel getChannel() {
        return channel;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
