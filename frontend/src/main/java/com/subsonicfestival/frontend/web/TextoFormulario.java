package com.subsonicfestival.frontend.web;

/**
 * Operaciones comunes para normalizar textos recibidos en formularios.
 */
public final class TextoFormulario {

    /**
     * Crea una instancia de {@code TextoFormulario} con los valores especificados.
     */
    private TextoFormulario() {
    }

    /**
     * Indica si el texto es nulo o solo contiene espacios en blanco.
     *
     * @param valor texto que se va a comprobar
     * @return {@code true} si no contiene texto significativo
     */
    public static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    /**
     * Recorta el texto y convierte los valores vacíos en {@code null}.
     *
     * @param valor texto original del formulario
     * @return texto normalizado o {@code null} si está vacío
     */
    public static String limpiar(String valor) {
        return estaVacio(valor) ? null : valor.trim();
    }
}
