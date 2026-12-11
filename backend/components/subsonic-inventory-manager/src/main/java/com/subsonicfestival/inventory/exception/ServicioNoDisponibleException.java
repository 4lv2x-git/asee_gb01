package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción que representa un error relacionado con servicio no disponibilidad.
 */
public class ServicioNoDisponibleException extends AppException {
    /**
     * Crea una instancia de {@code ServicioNoDisponibleException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ServicioNoDisponibleException(String mensaje) {
        super("SERVICIO_NO_DISPONIBLE", mensaje, HttpStatus.SERVICE_UNAVAILABLE);
    }
}
