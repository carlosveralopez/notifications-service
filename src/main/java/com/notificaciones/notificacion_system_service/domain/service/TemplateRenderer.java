package com.notificaciones.notificacion_system_service.domain.service;

import com.notificaciones.notificacion_system_service.domain.exception.MissingPayloadKeysException;
import com.notificaciones.notificacion_system_service.domain.model.Template;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resuelve los marcadores {{clave}} de una plantilla con los valores del payload.
 *
 * <p>Si alguna clave que aparece en el asunto o el cuerpo no esta presente en el payload se
 * lanza {@link MissingPayloadKeysException}, de modo que la notificacion no llegue a enviarse.
 */
public class TemplateRenderer {

    private static final Pattern MARCADOR = Pattern.compile("\\{\\{\\s*([\\w.-]+)\\s*}}");

    public RenderedEmail render(Template template, Map<String, Object> payload) {
        Map<String, Object> datos = payload == null ? Map.of() : payload;

        List<String> faltantes = clavesFaltantes(template, datos);
        if (!faltantes.isEmpty()) {
            throw new MissingPayloadKeysException(faltantes);
        }

        String asunto = sustituir(template.getSubject(), datos);
        String cuerpo = sustituir(template.getBody(), datos);
        return new RenderedEmail(asunto, cuerpo);
    }

    /**
     * Devuelve las claves que la plantilla necesita pero que no estan en el payload,
     * sin duplicados y conservando el orden de aparicion.
     */
    public List<String> clavesFaltantes(Template template, Map<String, Object> payload) {
        Set<String> requeridas = clavesRequeridas(template.getSubject());
        requeridas.addAll(clavesRequeridas(template.getBody()));

        List<String> faltantes = new ArrayList<>();
        for (String clave : requeridas) {
            if (payload == null || !payload.containsKey(clave) || payload.get(clave) == null) {
                faltantes.add(clave);
            }
        }
        return faltantes;
    }

    private Set<String> clavesRequeridas(String texto) {
        Set<String> claves = new LinkedHashSet<>();
        if (texto == null) {
            return claves;
        }
        Matcher matcher = MARCADOR.matcher(texto);
        while (matcher.find()) {
            claves.add(matcher.group(1));
        }
        return claves;
    }

    private String sustituir(String texto, Map<String, Object> payload) {
        if (texto == null) {
            return "";
        }
        Matcher matcher = MARCADOR.matcher(texto);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            Object valor = payload.get(matcher.group(1));
            matcher.appendReplacement(sb, Matcher.quoteReplacement(String.valueOf(valor)));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
