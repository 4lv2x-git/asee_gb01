package com.subsonicfestival.inventory.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción que representa un error relacionado con app.
 */
public class AppException extends RuntimeException {

    private final String codigo;
    private final HttpStatus status;

    /**
     * Crea una instancia de {@code AppException} con los valores especificados.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     * @param status Estado HTTP que se asignar? a la respuesta.
     */
    public AppException(String codigo, String mensaje, HttpStatus status) {
        super(mensaje);
        this.codigo = codigo;
        this.status = status;
    }

    /**
     * Devuelve el valor de código.
     *
     * @return valor correspondiente a código.
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve el valor de estado.
     *
     * @return valor correspondiente a estado.
     */
    public HttpStatus getStatus() {
        return status;
    }
}
