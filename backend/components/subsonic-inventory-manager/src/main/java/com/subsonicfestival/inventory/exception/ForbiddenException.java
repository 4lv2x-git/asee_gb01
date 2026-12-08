package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción que representa un error relacionado con forbidden.
 */
public class ForbiddenException extends AppException {
    /**
     * Crea una instancia de {@code ForbiddenException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ForbiddenException(String mensaje) {
        super("ACCESO_DENEGADO", mensaje, HttpStatus.FORBIDDEN);
    }

    /**
     * Crea una instancia de {@code ForbiddenException} con los valores especificados.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ForbiddenException(String codigo, String mensaje) {
        super(codigo, mensaje, HttpStatus.FORBIDDEN);
    }
}
