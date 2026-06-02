package com.notificaciones.notificacion_system_service.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notificaciones.notificacion_system_service.domain.model.NotificationStatus;
import com.notificaciones.notificacion_system_service.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotificationApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String json(Object body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    @Test
    void envioInmediatoDevuelveSentYPublicaResultado() throws Exception {
        Map<String, Object> request = Map.of(
                "userId", 5001,
                "email", "lucia@correo.com",
                "templateName", "PEDIDO_CONFIRMADO",
                "payload", Map.of("nombreUsuario", "Lucia", "numeroPedido", "A-2031"));

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.notificationId").isNumber())
                .andExpect(jsonPath("$.status").value("SENT"));

        verify(resultPublisher).publish(argThat(n -> n.getStatus() == NotificationStatus.SENT
                && n.getUserId() == 5001L));
    }

    @Test
    void bloqueaConRateLimitTrasSuperarElLimitePorHora() throws Exception {
        Map<String, Object> request = Map.of(
                "userId", 5002,
                "email", "ana@correo.com",
                "templateName", "BIENVENIDA",
                "payload", Map.of("nombreUsuario", "Ana"));
        String body = json(request);

        // Las 5 primeras pasan; la sexta ya se sale de la ventana.
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/notifications/send")
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isAccepted());
        }

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message")
                        .value("El usuario ha superado el límite de emails permitidos por hora."));
    }

    @Test
    void devuelve400SiElPayloadNoTraeTodasLasClaves() throws Exception {
        Map<String, Object> request = Map.of(
                "userId", 5003,
                "email", "lucia@correo.com",
                "templateName", "PEDIDO_CONFIRMADO",
                "payload", Map.of("nombreUsuario", "Lucia")); // falta numeroPedido

        mockMvc.perform(post("/api/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("El payload no contiene todas las claves requeridas por la plantilla."))
                .andExpect(jsonPath("$.details[0]").value("numeroPedido"));
    }

    @Test
    void filtraYpaginaElHistorial() throws Exception {
        Map<String, Object> request = Map.of(
                "userId", 5004,
                "email", "lucia@correo.com",
                "templateName", "BIENVENIDA",
                "payload", Map.of("nombreUsuario", "Lucia"));
        String body = json(request);
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/notifications/send")
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isAccepted());
        }

        mockMvc.perform(get("/api/notifications")
                        .param("userId", "5004")
                        .param("status", "SENT")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].userId").value(5004))
                .andExpect(jsonPath("$.content[0].status").value("SENT"));
    }

    @Test
    void devuelve404SiLaNotificacionNoExiste() throws Exception {
        mockMvc.perform(get("/api/notifications/999999/logs"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No se encontró la notificación solicitada."));
    }
}
