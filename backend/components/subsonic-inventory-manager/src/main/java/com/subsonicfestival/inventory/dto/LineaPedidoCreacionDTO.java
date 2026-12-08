package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Datos necesarios para añadir una línea a un pedido.
 */
@Schema(description = "Datos para crear una línea de pedido")
public class LineaPedidoCreacionDTO {

    @NotBlank
    @Schema(description = "Identificador del producto comprado", example = "prod-001")
    private String productoId;

    @NotNull
    @Min(1)
    @Schema(description = "Número de unidades solicitadas", example = "2")
    private Integer cantidad;

    @Schema(description = "Identificador del evento al que pertenece la entrada o pase", example = "evento-001", nullable = true)
    private String eventoId;

    @Schema(description = "Identificador del pase comprado", example = "pase-001", nullable = true)
    private String paseId;

    /**
     * Crea una instancia de {@code LineaPedidoCreacionDTO} con los valores especificados.
     */
    public LineaPedidoCreacionDTO() {
    }

    /**
     * Crea una instancia de {@code LineaPedidoCreacionDTO} con los valores especificados.
     *
     * @param productoId identificador del producto.
     * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     */
    public LineaPedidoCreacionDTO(String productoId, Integer cantidad, String eventoId, String paseId) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.eventoId = eventoId;
        this.paseId = paseId;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static LineaPedidoCreacionDTOBuilder builder() {
        return new LineaPedidoCreacionDTOBuilder();
    }

    /**
     * Devuelve el valor de identificador del producto.
     *
     * @return valor correspondiente a identificador del producto.
     */
    public String getProductoId() {
        return productoId;
    }

    /**
     * Establece el valor de identificador del producto.
     *
     * @param productoId identificador del producto.
     */
    public void setProductoId(String productoId) {
        this.productoId = productoId;
    }

    /**
     * Devuelve el valor de cantidad.
     *
     * @return valor correspondiente a cantidad.
     */
    public Integer getCantidad() {
        return cantidad;
    }

    /**
     * Establece el valor de cantidad.
     *
     * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
     */
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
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
     * Componente de la aplicación responsable de los datos para añadir una línea a un pedido.
     */
    public static class LineaPedidoCreacionDTOBuilder {
        private String productoId;
        private Integer cantidad;
        private String eventoId;
        private String paseId;

        /**
         * Asigna el valor indicado a identificador del producto para configurar el objeto.
         *
         * @param productoId identificador del producto.
         *
         * @return generador fluido configurado para la instancia.
         */
        public LineaPedidoCreacionDTOBuilder productoId(String productoId) {
            this.productoId = productoId;
            return this;
        }

        /**
         * Establece el valor de cantidad en el objeto que se construirá.
         *
         * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
         *
         * @return generador fluido con la configuración actual.
         */
        public LineaPedidoCreacionDTOBuilder cantidad(Integer cantidad) {
            this.cantidad = cantidad;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del evento para configurar el objeto.
         *
         * @param eventoId identificador del evento.
         *
         * @return generador fluido configurado para la instancia.
         */
        public LineaPedidoCreacionDTOBuilder eventoId(String eventoId) {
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
        public LineaPedidoCreacionDTOBuilder paseId(String paseId) {
            this.paseId = paseId;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public LineaPedidoCreacionDTO build() {
            return new LineaPedidoCreacionDTO(productoId, cantidad, eventoId, paseId);
        }
    }
}
