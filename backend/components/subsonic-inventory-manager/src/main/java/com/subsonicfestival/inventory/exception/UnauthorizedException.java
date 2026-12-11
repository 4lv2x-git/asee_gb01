package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción que representa un error relacionado con unauthorized.
 */
public class UnauthorizedException extends AppException {
    /**
     * Crea una instancia de {@code UnauthorizedException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public UnauthorizedException(String mensaje) {
        super("NO_AUTORIZADO", mensaje, HttpStatus.UNAUTHORIZED);
    }
}
