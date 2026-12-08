package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resultado que indica si un pase existe y pertenece al evento indicado.
 */
@Schema(description = "Resultado de comprobación de evento y pase")
public class ComprobacionPaseDTO {

    @Schema(description = "Identificador del evento", example = "evento-001")
    private String eventoId;

    @Schema(description = "Identificador del pase", example = "pase-001")
    private String paseId;

    @Schema(description = "Indica si el evento y el pase solicitado existen y están relacionados", example = "true")
    private Boolean existe;

    @Schema(description = "Nombre del pase, si existe", example = "Pase VIP 3 Días", nullable = true)
    private String nombrePase;

    @Schema(description = "Precio del pase proporcionado por el Gestor de Eventos", example = "120.00", nullable = true)
    private Double precio;

    /**
     * Crea una instancia de {@code ComprobacionPaseDTO} con los valores especificados.
     */
    public ComprobacionPaseDTO() {
    }

    /**
     * Crea una instancia de {@code ComprobacionPaseDTO} con los valores especificados.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @param existe Resultado que indica si el recurso o usuario existe.
     * @param nombrePase Nombre del pase asociado al evento.
     * @param precio Precio unitario del producto expresado en la moneda configurada.
     */
    public ComprobacionPaseDTO(String eventoId, String paseId, Boolean existe, String nombrePase, Double precio) {
        this.eventoId = eventoId;
        this.paseId = paseId;
        this.existe = existe;
        this.nombrePase = nombrePase;
        this.precio = precio;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static ComprobacionPaseDTOBuilder builder() {
        return new ComprobacionPaseDTOBuilder();
    }

    /**
     * Devuelve el valor de identificador del evento.
     *
     * @return valor correspondiente a identificador del evento.
     */
    public String getEventoId() {
        return eventoId;
    }

    /**
     * Establece el valor de identificador del evento.
     *
     * @param eventoId identificador del evento.
     */
    public void setEventoId(String eventoId) {
        this.eventoId = eventoId;
    }

    /**
     * Devuelve el valor de identificador del pase.
     *
     * @return valor correspondiente a identificador del pase.
     */
    public String getPaseId() {
        return paseId;
    }

    /**
     * Establece el valor de identificador del pase.
     *
     * @param paseId identificador del pase.
     */
    public void setPaseId(String paseId) {
        this.paseId = paseId;
    }

    /**
     * Devuelve existe.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    public Boolean getExiste() {
        return existe;
    }

    /**
     * Establece el valor de existe.
     *
     * @param existe Resultado que indica si el recurso o usuario existe.
     */
    public void setExiste(Boolean existe) {
        this.existe = existe;
    }

    /**
     * Devuelve el valor de nombre del pase.
     *
     * @return valor correspondiente a nombre del pase.
     */
    public String getNombrePase() {
        return nombrePase;
    }

    /**
     * Establece el valor de nombre del pase.
     *
     * @param nombrePase Nombre del pase asociado al evento.
     */
    public void setNombrePase(String nombrePase) {
        this.nombrePase = nombrePase;
    }

    /**
     * Devuelve el valor de precio.
     *
     * @return valor correspondiente a precio.
     */
    public Double getPrecio() {
        return precio;
    }

    /**
     * Establece el valor de precio.
     *
     * @param precio Precio unitario del producto expresado en la moneda configurada.
     */
    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    /**
     * Componente de la aplicación responsable de la existencia y relación entre un evento y un pase.
     */
    public static class ComprobacionPaseDTOBuilder {
        private String eventoId;
        private String paseId;
        private Boolean existe;
        private String nombrePase;
        private Double precio;

        /**
         * Asigna el valor indicado a identificador del evento para configurar el objeto.
         *
         * @param eventoId identificador del evento.
         *
         * @return generador fluido configurado para la instancia.
         */
        public ComprobacionPaseDTOBuilder eventoId(String eventoId) {
            this.eventoId = eventoId;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del pase para configurar el objeto.
         *
         * @param paseId identificador del pase.
         *
         * @return generador fluido configurado para la instancia.
         */
        public ComprobacionPaseDTOBuilder paseId(String paseId) {
            this.paseId = paseId;
            return this;
        }

        /**
         * Establece el valor de existe en el objeto que se construirá.
         *
         * @param existe Resultado que indica si el recurso o usuario existe.
         *
         * @return generador fluido con la configuración actual.
         */
        public ComprobacionPaseDTOBuilder existe(Boolean existe) {
            this.existe = existe;
            return this;
        }

        /**
         * Establece el valor de nombre del pase en el objeto que se construirá.
         *
         * @param nombrePase Nombre del pase asociado al evento.
         *
         * @return generador fluido con la configuración actual.
         */
        public ComprobacionPaseDTOBuilder nombrePase(String nombrePase) {
            this.nombrePase = nombrePase;
            return this;
        }

        /**
         * Establece el valor de precio en el objeto que se construirá.
         *
         * @param precio Precio unitario del producto expresado en la moneda configurada.
         *
         * @return generador fluido con la configuración actual.
         */
        public ComprobacionPaseDTOBuilder precio(Double precio) {
            this.precio = precio;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public ComprobacionPaseDTO build() {
            return new ComprobacionPaseDTO(eventoId, paseId, existe, nombrePase, precio);
        }
    }
}
