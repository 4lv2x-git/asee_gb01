package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Objeto de transferencia de datos de Error.
 */
@Schema(description = "Estructura de respuesta para errores de la API")
public class ErrorDTO {

    @Schema(description = "Código de error identificador", example = "STOCK_INSUFICIENTE")
    private String codigo;

    @Schema(description = "Mensaje explicativo del error", example = "No hay stock suficiente para completar la operación.")
    private String mensaje;

    /**
     * Crea una instancia de {@code ErrorDTO} con los valores especificados.
     */
    public ErrorDTO() {
    }

    /**
     * Crea una instancia de {@code ErrorDTO} con los valores especificados.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public ErrorDTO(String codigo, String mensaje) {
        this.codigo = codigo;
        this.mensaje = mensaje;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static ErrorDTOBuilder builder() {
        return new ErrorDTOBuilder();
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
     * Establece el valor de código.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Devuelve el valor de mensaje.
     *
     * @return valor correspondiente a mensaje.
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Establece el valor de mensaje.
     *
     * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
     */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    /**
     * Componente de la aplicación responsable de error datos de entrada.
     */
    public static class ErrorDTOBuilder {
        private String codigo;
        private String mensaje;

        /**
         * Establece el valor de código en el objeto que se construirá.
         *
         * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
         *
         * @return generador fluido con la configuración actual.
         */
        public ErrorDTOBuilder codigo(String codigo) {
            this.codigo = codigo;
            return this;
        }

        /**
         * Establece el valor de mensaje en el objeto que se construirá.
         *
         * @param mensaje Texto descriptivo que acompa?a el resultado o el error.
         *
         * @return generador fluido con la configuración actual.
         */
        public ErrorDTOBuilder mensaje(String mensaje) {
            this.mensaje = mensaje;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public ErrorDTO build() {
            return new ErrorDTO(codigo, mensaje);
        }
    }
}
