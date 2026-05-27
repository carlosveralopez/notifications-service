package com.notificaciones.notificacion_system_service.domain.exception;

import java.util.List;

/**
 * Se lanza cuando el payload de la notificación no contiene todas las claves que exige la
 * plantilla. La notificacion debe quedar FAILED sin intentar el envio.
 */
public class MissingPayloadKeysException extends RuntimeException {

    private final List<String> missingKeys;

    public MissingPayloadKeysException(List<String> missingKeys) {
        super("El payload no contiene todas las claves requeridas por la plantilla.");

        this.missingKeys = missingKeys;
    }



    public List<String> getMissingKeys() {
        return missingKeys;
    }



}
