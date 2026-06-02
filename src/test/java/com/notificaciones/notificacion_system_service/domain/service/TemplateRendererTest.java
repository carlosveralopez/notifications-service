package com.notificaciones.notificacion_system_service.domain.service;

import com.notificaciones.notificacion_system_service.domain.exception.MissingPayloadKeysException;
import com.notificaciones.notificacion_system_service.domain.model.Template;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TemplateRendererTest {

    private final TemplateRenderer renderer = new TemplateRenderer();

    private Template plantilla(String subject, String body) {
        return new Template(1L, "PLANTILLA", subject, body, LocalDateTime.now());
    }

    @Test
    void resuelve_los_marcadores_con_el_payload() {
        Template template = plantilla("Pedido de {{nombreUsuario}}",
                "Hola {{nombreUsuario}}, tu pedido {{numeroPedido}} ha sido confirmado.");

        RenderedEmail email = renderer.render(template,
                Map.of("nombreUsuario", "Marta", "numeroPedido", "B-7742"));

        assertThat(email.subject()).isEqualTo("Pedido de Marta");
        assertThat(email.body()).isEqualTo("Hola Marta, tu pedido B-7742 ha sido confirmado.");
    }

    @Test
    void lanza_excepcion_si_falta_alguna_clave() {
        Template template = plantilla("Asunto", "Hola {{nombreUsuario}}, pedido {{numeroPedido}}.");

        assertThatThrownBy(() -> renderer.render(template, Map.of("nombreUsuario", "Carlos")))
                .isInstanceOf(MissingPayloadKeysException.class)
                .satisfies(ex -> assertThat(((MissingPayloadKeysException) ex).getMissingKeys())
                        .containsExactly("numeroPedido"));
    }

    @Test
    void detecta_claves_faltantes_sin_duplicados() {
        Template template = plantilla("{{a}}", "{{a}} {{b}} {{b}}");

        assertThat(renderer.clavesFaltantes(template, Map.of("a", "x")))
                .containsExactly("b");
    }
}
