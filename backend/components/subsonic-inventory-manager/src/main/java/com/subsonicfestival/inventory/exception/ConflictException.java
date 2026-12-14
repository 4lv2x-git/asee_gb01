package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción que representa un error relacionado con conflict.
 */
public class ConflictException extends AppException {
    /**
     * Crea una instancia de {@code ConflictException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ConflictException(String mensaje) {
        super("CONFLICTO", mensaje, HttpStatus.CONFLICT);
    }

    /**
     * Crea una instancia de {@code ConflictException} con los valores especificados.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ConflictException(String codigo, String mensaje) {
        super(codigo, mensaje, HttpStatus.CONFLICT);
    }
}
