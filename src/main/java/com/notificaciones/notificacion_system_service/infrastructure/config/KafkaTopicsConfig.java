package com.notificaciones.notificacion_system_service.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declara los topics para que KafkaAdmin los cree al arrancar si no existen. No se activa en
 * tests, donde los topics los gestiona el broker embebido.
 */
@Configuration
@Profile("!test")
public class KafkaTopicsConfig {

    @Bean
    public NewTopic inboundTopic(NotificationProperties properties) {
        return TopicBuilder.name(properties.getKafka().getInboundTopic()).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic outboundTopic(NotificationProperties properties) {
        return TopicBuilder.name(properties.getKafka().getOutboundTopic()).partitions(1).replicas(1).build();
    }
}
