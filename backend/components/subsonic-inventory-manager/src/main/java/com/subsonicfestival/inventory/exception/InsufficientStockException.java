package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción que representa un error relacionado con insufficient stock.
 */
public class InsufficientStockException extends AppException {
    /**
     * Crea una instancia de {@code InsufficientStockException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public InsufficientStockException(String mensaje) {
        super("STOCK_INSUFICIENTE", mensaje, HttpStatus.CONFLICT);
    }
}
