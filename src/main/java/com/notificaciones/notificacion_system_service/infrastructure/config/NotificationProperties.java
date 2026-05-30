package com.notificaciones.notificacion_system_service.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "notifications")
public class NotificationProperties {

    private final RateLimit rateLimit = new RateLimit();
    private final Retry retry = new Retry();
    private final Email email = new Email();
    private final Kafka kafka = new Kafka();

    public RateLimit getRateLimit() {
        return rateLimit;
    }

    public Retry getRetry() {
        return retry;
    }

    public Email getEmail() {
        return email;
    }

    public Kafka getKafka() {
        return kafka;
    }

    public static class RateLimit {
        /** Maximo de emails por usuario dentro de la ventana. */
        private int maxPerHour = 5;
        /** Duracion de la ventana en segundos (1 hora por defecto). */
        private long windowSeconds = 3600;
        /** Prefijo de la clave en Redis; se completa con el userId. */
        private String keyPrefix = "rate_limit:email:";

        public int getMaxPerHour() {
            return maxPerHour;
        }

        public void setMaxPerHour(int maxPerHour) {
            this.maxPerHour = maxPerHour;
        }

        public long getWindowSeconds() {
            return windowSeconds;
        }

        public void setWindowSeconds(long windowSeconds) {
            this.windowSeconds = windowSeconds;
        }

        public String getKeyPrefix() {
            return keyPrefix;
        }

        public void setKeyPrefix(String keyPrefix) {
            this.keyPrefix = keyPrefix;
        }
    }

    public static class Retry {
        private int maxAttempts = 3;
        private long baseDelayMinutes = 2;
        private int multiplier = 4;
        /** Tamano de chunk del Job Batch de reproceso. */
        private int chunkSize = 10;

        public int getMaxAttempts() {
            return maxAttempts;
        }

        public void setMaxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
        }

        public int getChunkSize() {
            return chunkSize;
        }

        public void setChunkSize(int chunkSize) {
            this.chunkSize = chunkSize;
        }

        public long getBaseDelayMinutes() {
            return baseDelayMinutes;
        }

        public void setBaseDelayMinutes(long baseDelayMinutes) {
            this.baseDelayMinutes = baseDelayMinutes;
        }

        public int getMultiplier() {
            return multiplier;
        }

        public void setMultiplier(int multiplier) {
            this.multiplier = multiplier;
        }
    }

    public static class Email {
        /**
         * Probabilidad [0,1] de simular un fallo tecnico de envio. Util para ver el backoff en
         * accion sin un SMTP real. Por defecto 0: el envio simulado siempre tiene exito.
         */
        private double failureRate = 0.0;

        public double getFailureRate() {
            return failureRate;
        }

        public void setFailureRate(double failureRate) {
            this.failureRate = failureRate;
        }
    }

    public static class Kafka {
        /** Topic del que se consumen las solicitudes de envio. */
        private String inboundTopic = "notifications.send.requested";
        /** Topic donde se publica el resultado del procesamiento. */
        private String outboundTopic = "notifications.result";

        public String getInboundTopic() {
            return inboundTopic;
        }

        public void setInboundTopic(String inboundTopic) {
            this.inboundTopic = inboundTopic;
        }

        public String getOutboundTopic() {
            return outboundTopic;
        }

        public void setOutboundTopic(String outboundTopic) {
            this.outboundTopic = outboundTopic;
        }
    }
}
