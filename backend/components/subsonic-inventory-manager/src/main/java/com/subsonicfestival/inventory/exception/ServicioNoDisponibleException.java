package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

public class ServicioNoDisponibleException extends AppException {
    public ServicioNoDisponibleException(String mensaje) {
        super("SERVICIO_NO_DISPONIBLE", mensaje, HttpStatus.SERVICE_UNAVAILABLE);
    }
}
