package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notificaciones.notificacion_system_service.application.port.in.NotificationHistoryQuery;
import com.notificaciones.notificacion_system_service.application.port.out.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = {
        "spring.kafka.listener.auto-startup=true",
        "spring.datasource.url=jdbc:h2:mem:notif_kafka;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE"
})
@ActiveProfiles("test")
@EmbeddedKafka(partitions = 1, topics = {"notifications.send.requested"})
class KafkaIdempotencyIntegrationTest {

    private static final long USER_ID = 7007L;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void eventoDuplicadoNoGeneraNotificacionRepetida() throws Exception {
        String evento = objectMapper.writeValueAsString(Map.of(
                "eventId", "evt-idem-001",
                "userId", USER_ID,
                "email", "diego@correo.com",
                "templateName", "BIENVENIDA",
                "payload", Map.of("nombreUsuario", "Carlos")));

        kafkaTemplate.send("notifications.send.requested", "k", evento);
        await().atMost(Duration.ofSeconds(20)).until(() -> contar() == 1);

        // El segundo evento, identico, debe ignorarse por idempotencia.
        kafkaTemplate.send("notifications.send.requested", "k", evento);
        await().during(Duration.ofSeconds(3)).atMost(Duration.ofSeconds(10)).until(() -> contar() == 1);

        assertThat(contar()).isEqualTo(1);
    }

    private long contar() {
        NotificationHistoryQuery query = new NotificationHistoryQuery(
                USER_ID, null, null, null, 0, 100, "createdAt", NotificationHistoryQuery.Direction.DESC);
        return notificationRepository.search(query).totalElements();
    }
}
