package com.subsonicfestival.frontend.web;

/**
 * Error de comunicacion con un microservicio externo.
 *
 * <p>Evita que una caida de festivales o inventario rompa el panel: los
 * controladores capturan la excepcion y muestran un aviso en la propia pagina.</p>
 */
public class ServicioExternoException extends RuntimeException {

    /**
     * Crea una instancia de {@code ServicioExternoException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ServicioExternoException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea una instancia de {@code ServicioExternoException} con los valores especificados.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     * @param causa Excepci?n original que explica el fallo de la operaci?n.
     */
    public ServicioExternoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
