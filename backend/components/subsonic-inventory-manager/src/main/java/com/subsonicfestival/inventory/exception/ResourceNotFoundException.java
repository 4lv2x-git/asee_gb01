package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción que representa un error relacionado con resource not found.
 */
public class ResourceNotFoundException extends AppException {
    /**
     * Crea una instancia de {@code ResourceNotFoundException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ResourceNotFoundException(String mensaje) {
        super("RECURSO_NO_ENCONTRADO", mensaje, HttpStatus.NOT_FOUND);
    }

    /**
     * Crea una instancia de {@code ResourceNotFoundException} con los valores especificados.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ResourceNotFoundException(String codigo, String mensaje) {
        super(codigo, mensaje, HttpStatus.NOT_FOUND);
    }
}
