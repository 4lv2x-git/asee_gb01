package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Datos de una entrada o pase adquirido por un usuario.
 */
@Schema(description = "Datos de una entrada o pase adquirido por un usuario")
public class EntradaAdquiridaDTO {

    @Schema(description = "Identificador único de la entrada adquirida", example = "ent-001")
    private String id;

    @Schema(description = "Pedido al que pertenece la entrada", example = "ped-001")
    private String pedidoId;

    @Schema(description = "Usuario que adquirió la entrada", example = "usr-123")
    private String usuarioId;

    @Schema(description = "Producto asociado a la entrada o pase", example = "prod-001")
    private String productoId;

    @Schema(description = "Evento/festival al que corresponde", example = "evento-001", nullable = true)
    private String eventoId;

    @Schema(description = "Pase concreto adquirido", example = "pase-001", nullable = true)
    private String paseId;

    @Schema(description = "Fecha de adquisición")
    private LocalDateTime fechaCompra;

    @Schema(description = "Estado de la entrada y de su eventual solicitud de cancelación", example = "VALIDA")
    private String estado;

    /**
     * Crea una instancia de {@code EntradaAdquiridaDTO} con los valores especificados.
     */
    public EntradaAdquiridaDTO() {
    }

    /**
     * Crea una instancia de {@code EntradaAdquiridaDTO} con los valores especificados.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param pedidoId identificador del pedido.
     * @param usuarioId identificador del usuario.
     * @param productoId identificador del producto.
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @param fechaCompra Fecha en que se registra la compra.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     */
    public EntradaAdquiridaDTO(String id, String pedidoId, String usuarioId, String productoId, String eventoId, String paseId, LocalDateTime fechaCompra, String estado) {
        this.id = id;
        this.pedidoId = pedidoId;
        this.usuarioId = usuarioId;
        this.productoId = productoId;
        this.eventoId = eventoId;
        this.paseId = paseId;
        this.fechaCompra = fechaCompra;
        this.estado = estado;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static EntradaAdquiridaDTOBuilder builder() {
        return new EntradaAdquiridaDTOBuilder();
    }

    /**
     * Devuelve el valor de identificador.
     *
     * @return valor correspondiente a identificador.
     */
    public String getId() {
        return id;
    }

    /**
     * Establece el valor de identificador.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Devuelve el valor de identificador del pedido.
     *
     * @return valor correspondiente a identificador del pedido.
     */
    public String getPedidoId() {
        return pedidoId;
    }

    /**
     * Establece el valor de identificador del pedido.
     *
     * @param pedidoId identificador del pedido.
     */
    public void setPedidoId(String pedidoId) {
        this.pedidoId = pedidoId;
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
     * Devuelve el valor de fecha compra.
     *
     * @return valor correspondiente a fecha compra.
     */
    public LocalDateTime getFechaCompra() {
        return fechaCompra;
    }

    /**
     * Establece el valor de fecha compra.
     *
     * @param fechaCompra Fecha en que se registra la compra.
     */
    public void setFechaCompra(LocalDateTime fechaCompra) {
        this.fechaCompra = fechaCompra;
    }

    /**
     * Devuelve el valor de estado.
     *
     * @return valor correspondiente a estado.
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece el valor de estado.
     *
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Componente de la aplicación responsable de una entrada adquirida por un usuario.
     */
    public static class EntradaAdquiridaDTOBuilder {
        private String id;
        private String pedidoId;
        private String usuarioId;
        private String productoId;
        private String eventoId;
        private String paseId;
        private LocalDateTime fechaCompra;
        private String estado;

        /**
         * Establece el valor de identificador en el objeto que se construirá.
         *
         * @param id Identificador del recurso que se consulta, crea o modifica.
         *
         * @return generador fluido con la configuración actual.
         */
        public EntradaAdquiridaDTOBuilder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del pedido para configurar el objeto.
         *
         * @param pedidoId identificador del pedido.
         *
         * @return generador fluido configurado para la instancia.
         */
        public EntradaAdquiridaDTOBuilder pedidoId(String pedidoId) {
            this.pedidoId = pedidoId;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del usuario para configurar el objeto.
         *
         * @param usuarioId identificador del usuario.
         *
         * @return generador fluido configurado para la instancia.
         */
        public EntradaAdquiridaDTOBuilder usuarioId(String usuarioId) {
            this.usuarioId = usuarioId;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del producto para configurar el objeto.
         *
         * @param productoId identificador del producto.
         *
         * @return generador fluido configurado para la instancia.
         */
        public EntradaAdquiridaDTOBuilder productoId(String productoId) {
            this.productoId = productoId;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del evento para configurar el objeto.
         *
         * @param eventoId identificador del evento.
         *
         * @return generador fluido configurado para la instancia.
         */
        public EntradaAdquiridaDTOBuilder eventoId(String eventoId) {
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
        public EntradaAdquiridaDTOBuilder paseId(String paseId) {
            this.paseId = paseId;
            return this;
        }

        /**
         * Establece el valor de fecha compra en el objeto que se construirá.
         *
         * @param fechaCompra Fecha en que se registra la compra.
         *
         * @return generador fluido con la configuración actual.
         */
        public EntradaAdquiridaDTOBuilder fechaCompra(LocalDateTime fechaCompra) {
            this.fechaCompra = fechaCompra;
            return this;
        }

        /**
         * Establece el valor de estado en el objeto que se construirá.
         *
         * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
         *
         * @return generador fluido con la configuración actual.
         */
        public EntradaAdquiridaDTOBuilder estado(String estado) {
            this.estado = estado;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public EntradaAdquiridaDTO build() {
            return new EntradaAdquiridaDTO(id, pedidoId, usuarioId, productoId, eventoId, paseId, fechaCompra, estado);
        }
    }
}
