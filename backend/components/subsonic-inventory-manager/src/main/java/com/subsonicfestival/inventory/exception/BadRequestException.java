package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción que representa un error relacionado con bad solicitud HTTP.
 */
public class BadRequestException extends AppException {
    /**
     * Crea una instancia de {@code BadRequestException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public BadRequestException(String mensaje) {
        super("PARAMETROS_INVALIDOS", mensaje, HttpStatus.BAD_REQUEST);
    }

    /**
     * Crea una instancia de {@code BadRequestException} con los valores especificados.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public BadRequestException(String codigo, String mensaje) {
        super(codigo, mensaje, HttpStatus.BAD_REQUEST);
    }
}
