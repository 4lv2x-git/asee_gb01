package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos de una línea de pedido.
 */
@Schema(description = "Detalle de una línea dentro de un pedido")
public class LineaPedidoDTO {

    @Schema(description = "Identificador del producto comprado", example = "prod-001")
    private String productoId;

    @Schema(description = "Nombre comercial del producto", example = "Entrada General - Subsonic Day 1")
    private String nombreProducto;

    @Schema(description = "Cantidad comprada", example = "2")
    private Integer cantidad;

    @Schema(description = "Precio unitario aplicado", example = "45.50")
    private Double precioUnitario;

    @Schema(description = "Subtotal de la línea de pedido", example = "91.00")
    private Double subtotal;

    @Schema(description = "Identificador del evento si aplica", example = "evento-001", nullable = true)
    private String eventoId;

    @Schema(description = "Identificador del pase si aplica", example = "pase-001", nullable = true)
    private String paseId;

    /**
     * Crea una instancia de {@code LineaPedidoDTO} con los valores especificados.
     */
    public LineaPedidoDTO() {
    }

    /**
     * Crea una instancia de {@code LineaPedidoDTO} con los valores especificados.
     *
     * @param productoId identificador del producto.
     * @param nombreProducto Nombre comercial que se asigna al producto.
     * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
     * @param precioUnitario Precio de una unidad del producto en el pedido.
     * @param subtotal Importe de la l?nea antes de sumar el resto de conceptos.
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     */
    public LineaPedidoDTO(String productoId, String nombreProducto, Integer cantidad, Double precioUnitario, Double subtotal, String eventoId, String paseId) {
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
        this.eventoId = eventoId;
        this.paseId = paseId;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static LineaPedidoDTOBuilder builder() {
        return new LineaPedidoDTOBuilder();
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
     * Devuelve el valor de nombre del producto.
     *
     * @return valor correspondiente a nombre del producto.
     */
    public String getNombreProducto() {
        return nombreProducto;
    }

    /**
     * Establece el valor de nombre del producto.
     *
     * @param nombreProducto Nombre comercial que se asigna al producto.
     */
    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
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
     * Devuelve el valor de precio unitario.
     *
     * @return valor correspondiente a precio unitario.
     */
    public Double getPrecioUnitario() {
        return precioUnitario;
    }

    /**
     * Establece el valor de precio unitario.
     *
     * @param precioUnitario Precio de una unidad del producto en el pedido.
     */
    public void setPrecioUnitario(Double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    /**
     * Devuelve el valor de subtotal.
     *
     * @return valor correspondiente a subtotal.
     */
    public Double getSubtotal() {
        return subtotal;
    }

    /**
     * Establece el valor de subtotal.
     *
     * @param subtotal Importe de la l?nea antes de sumar el resto de conceptos.
     */
    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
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
     * Componente de la aplicación responsable de una línea de un pedido.
     */
    public static class LineaPedidoDTOBuilder {
        private String productoId;
        private String nombreProducto;
        private Integer cantidad;
        private Double precioUnitario;
        private Double subtotal;
        private String eventoId;
        private String paseId;

        /**
         * Asigna el valor indicado a identificador del producto para configurar el objeto.
         *
         * @param productoId identificador del producto.
         *
         * @return generador fluido configurado para la instancia.
         */
        public LineaPedidoDTOBuilder productoId(String productoId) {
            this.productoId = productoId;
            return this;
        }

        /**
         * Establece el valor de nombre del producto en el objeto que se construirá.
         *
         * @param nombreProducto Nombre comercial que se asigna al producto.
         *
         * @return generador fluido con la configuración actual.
         */
        public LineaPedidoDTOBuilder nombreProducto(String nombreProducto) {
            this.nombreProducto = nombreProducto;
            return this;
        }

        /**
         * Establece el valor de cantidad en el objeto que se construirá.
         *
         * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
         *
         * @return generador fluido con la configuración actual.
         */
        public LineaPedidoDTOBuilder cantidad(Integer cantidad) {
            this.cantidad = cantidad;
            return this;
        }

        /**
         * Establece el valor de precio unitario en el objeto que se construirá.
         *
         * @param precioUnitario Precio de una unidad del producto en el pedido.
         *
         * @return generador fluido con la configuración actual.
         */
        public LineaPedidoDTOBuilder precioUnitario(Double precioUnitario) {
            this.precioUnitario = precioUnitario;
            return this;
        }

        /**
         * Establece el valor de subtotal en el objeto que se construirá.
         *
         * @param subtotal Importe de la l?nea antes de sumar el resto de conceptos.
         *
         * @return generador fluido con la configuración actual.
         */
        public LineaPedidoDTOBuilder subtotal(Double subtotal) {
            this.subtotal = subtotal;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del evento para configurar el objeto.
         *
         * @param eventoId identificador del evento.
         *
         * @return generador fluido configurado para la instancia.
         */
        public LineaPedidoDTOBuilder eventoId(String eventoId) {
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
        public LineaPedidoDTOBuilder paseId(String paseId) {
            this.paseId = paseId;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public LineaPedidoDTO build() {
            return new LineaPedidoDTO(productoId, nombreProducto, cantidad, precioUnitario, subtotal, eventoId, paseId);
        }
    }
}
