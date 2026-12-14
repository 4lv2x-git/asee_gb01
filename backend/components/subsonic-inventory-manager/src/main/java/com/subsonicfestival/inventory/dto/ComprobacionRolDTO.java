package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resultado de la comprobación de los permisos asociados al rol de un usuario.
 */
@Schema(description = "Resultado de comprobación de rol de usuario")
public class ComprobacionRolDTO {

    @Schema(description = "Identificador del usuario", example = "usr-123")
    private String usuarioId;

    @Schema(description = "Indica si el usuario tiene rol cliente", example = "true")
    private Boolean esCliente;

    /**
     * Crea una instancia de {@code ComprobacionRolDTO} con los valores especificados.
     */
    public ComprobacionRolDTO() {
    }

    /**
     * Crea una instancia de {@code ComprobacionRolDTO} con los valores especificados.
     *
     * @param usuarioId identificador del usuario.
     * @param esCliente Resultado de la comprobaci?n de que el usuario tiene rol de cliente.
     */
    public ComprobacionRolDTO(String usuarioId, Boolean esCliente) {
        this.usuarioId = usuarioId;
        this.esCliente = esCliente;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static ComprobacionRolDTOBuilder builder() {
        return new ComprobacionRolDTOBuilder();
    }

    /**
     * Devuelve el valor de identificador del usuario.
     *
     * @return valor correspondiente a identificador del usuario.
     */
    public String getUsuarioId() {
        return usuarioId;
    }

    /**
     * Establece el valor de identificador del usuario.
     *
     * @param usuarioId identificador del usuario.
     */
    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }

    /**
     * Devuelve es cliente.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    public Boolean getEsCliente() {
        return esCliente;
    }

    /**
     * Establece el valor de es cliente.
     *
     * @param esCliente Resultado de la comprobaci?n de que el usuario tiene rol de cliente.
     */
    public void setEsCliente(Boolean esCliente) {
        this.esCliente = esCliente;
    }

    /**
     * Componente de la aplicación responsable de la autorización asociada al rol de un usuario.
     */
    public static class ComprobacionRolDTOBuilder {
        private String usuarioId;
        private Boolean esCliente;

        /**
         * Asigna el valor indicado a identificador del usuario para configurar el objeto.
         *
         * @param usuarioId identificador del usuario.
         *
         * @return generador fluido configurado para la instancia.
         */
        public ComprobacionRolDTOBuilder usuarioId(String usuarioId) {
            this.usuarioId = usuarioId;
            return this;
        }

        /**
         * Establece el valor de es cliente en el objeto que se construirá.
         *
         * @param esCliente Resultado de la comprobaci?n de que el usuario tiene rol de cliente.
         *
         * @return generador fluido con la configuración actual.
         */
        public ComprobacionRolDTOBuilder esCliente(Boolean esCliente) {
            this.esCliente = esCliente;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public ComprobacionRolDTO build() {
            return new ComprobacionRolDTO(usuarioId, esCliente);
        }
    }
}
