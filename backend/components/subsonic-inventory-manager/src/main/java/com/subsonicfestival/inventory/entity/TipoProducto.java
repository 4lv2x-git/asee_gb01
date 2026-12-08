package com.subsonicfestival.inventory.entity;

/**
 * Tipos de producto admitidos por el inventario.
 */
public enum TipoProducto {
    ENTRADA("entrada"),
    PASE("pase"),
    MERCHANDISING("merchandising");

    private final String valor;

    TipoProducto(String valor) {
        this.valor = valor;
    }

    /**
     * Devuelve el valor de valor.
     *
     * @return valor correspondiente a valor.
     */
    public String getValor() {
        return valor;
    }

    /**
     * Gestiona la operación de string.
     *
     * @param texto Texto que se normaliza, busca o muestra.
     *
     * @return resultado de la operación de los tipos de producto admitidos.
     *
     * @throws IllegalArgumentException si alguno de los argumentos no es válido.
     */
    public static TipoProducto fromString(String texto) {
        if (texto == null) return null;
        for (TipoProducto tipo : TipoProducto.values()) {
            if (tipo.valor.equalsIgnoreCase(texto.trim()) || tipo.name().equalsIgnoreCase(texto.trim())) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de producto no válido: " + texto);
    }
}
