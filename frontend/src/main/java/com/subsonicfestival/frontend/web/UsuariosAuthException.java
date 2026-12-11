package com.subsonicfestival.frontend.web;

/**
 * Error devuelto por el microservicio de usuarios o por la comunicacion con el.
 */
public class UsuariosAuthException extends RuntimeException {

    private final int estado;

    /**
     * Crea una instancia de {@code UsuariosAuthException} con los valores especificados.
     *
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     * @param causa Excepci?n original que explica el fallo de la operaci?n.
     */
    public UsuariosAuthException(int estado, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.estado = estado;
    }

    /**
     * Crea una instancia de {@code UsuariosAuthException} con los valores especificados.
     *
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public UsuariosAuthException(int estado, String mensaje) {
        this(estado, mensaje, null);
    }

    /**
     * Devuelve el valor de estado.
     *
     * @return valor correspondiente a estado.
     */
    public int getEstado() {
        return estado;
    }

    /**
     * Indica si se cumple la condición de es sesión invalida.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    public boolean esSesionInvalida() {
        return estado == 401 || estado == 403;
    }
}
