package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Datos de un pedido y de sus líneas.
 */
@Schema(description = "Detalle completo de un pedido y sus entradas asociadas")
public class PedidoDTO {

    @Schema(description = "Identificador único del pedido", example = "ped-001")
    private String id;

    @Schema(description = "ID del usuario comprador", example = "usr-123")
    private String usuarioId;

    @Schema(description = "Líneas de productos comprados")
    private List<LineaPedidoDTO> lineas;

    @Schema(description = "Fecha y hora en la que se registró la compra")
    private LocalDateTime fechaCompra;

    @Schema(description = "Importe total calculado por el backend", example = "91.00")
    private Double importeTotal;

    @Schema(description = "Estado actual del pedido", example = "COMPLETADO")
    private String estado;

    @Schema(description = "Entradas o pases asociados al pedido")
    private List<EntradaAdquiridaDTO> entradas;

    /**
     * Crea una instancia de {@code PedidoDTO} con los valores especificados.
     */
    public PedidoDTO() {
    }

    /**
     * Crea una instancia de {@code PedidoDTO} con los valores especificados.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param usuarioId identificador del usuario.
     * @param lineas L?neas de producto que componen el pedido.
     * @param fechaCompra Fecha en que se registra la compra.
     * @param importeTotal Importe total calculado para el pedido.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param entradas Entradas adquiridas que se incluir?n en la respuesta o pedido.
     */
    public PedidoDTO(String id, String usuarioId, List<LineaPedidoDTO> lineas, LocalDateTime fechaCompra, Double importeTotal, String estado, List<EntradaAdquiridaDTO> entradas) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.lineas = lineas;
        this.fechaCompra = fechaCompra;
        this.importeTotal = importeTotal;
        this.estado = estado;
        this.entradas = entradas;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static PedidoDTOBuilder builder() {
        return new PedidoDTOBuilder();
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
     * Devuelve el valor de lineas.
     *
     * @return valor correspondiente a lineas.
     */
    public List<LineaPedidoDTO> getLineas() {
        return lineas;
    }

    /**
     * Establece el valor de lineas.
     *
     * @param lineas L?neas de producto que componen el pedido.
     */
    public void setLineas(List<LineaPedidoDTO> lineas) {
        this.lineas = lineas;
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
     * Devuelve el valor de importe total.
     *
     * @return valor correspondiente a importe total.
     */
    public Double getImporteTotal() {
        return importeTotal;
    }

    /**
     * Establece el valor de importe total.
     *
     * @param importeTotal Importe total calculado para el pedido.
     */
    public void setImporteTotal(Double importeTotal) {
        this.importeTotal = importeTotal;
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
     * Devuelve el valor de entradas.
     *
     * @return valor correspondiente a entradas.
     */
    public List<EntradaAdquiridaDTO> getEntradas() {
        return entradas;
    }

    /**
     * Establece el valor de entradas.
     *
     * @param entradas Entradas adquiridas que se incluir?n en la respuesta o pedido.
     */
    public void setEntradas(List<EntradaAdquiridaDTO> entradas) {
        this.entradas = entradas;
    }

    /**
     * Componente de la aplicación responsable de un pedido.
     */
    public static class PedidoDTOBuilder {
        private String id;
        private String usuarioId;
        private List<LineaPedidoDTO> lineas;
        private LocalDateTime fechaCompra;
        private Double importeTotal;
        private String estado;
        private List<EntradaAdquiridaDTO> entradas;

        /**
         * Establece el valor de identificador en el objeto que se construirá.
         *
         * @param id Identificador del recurso que se consulta, crea o modifica.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoDTOBuilder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del usuario para configurar el objeto.
         *
         * @param usuarioId identificador del usuario.
         *
         * @return generador fluido configurado para la instancia.
         */
        public PedidoDTOBuilder usuarioId(String usuarioId) {
            this.usuarioId = usuarioId;
            return this;
        }

        /**
         * Establece el valor de lineas en el objeto que se construirá.
         *
         * @param lineas L?neas de producto que componen el pedido.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoDTOBuilder lineas(List<LineaPedidoDTO> lineas) {
            this.lineas = lineas;
            return this;
        }

        /**
         * Establece el valor de fecha compra en el objeto que se construirá.
         *
         * @param fechaCompra Fecha en que se registra la compra.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoDTOBuilder fechaCompra(LocalDateTime fechaCompra) {
            this.fechaCompra = fechaCompra;
            return this;
        }

        /**
         * Establece el valor de importe total en el objeto que se construirá.
         *
         * @param importeTotal Importe total calculado para el pedido.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoDTOBuilder importeTotal(Double importeTotal) {
            this.importeTotal = importeTotal;
            return this;
        }

        /**
         * Establece el valor de estado en el objeto que se construirá.
         *
         * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoDTOBuilder estado(String estado) {
            this.estado = estado;
            return this;
        }

        /**
         * Establece el valor de entradas en el objeto que se construirá.
         *
         * @param entradas Entradas adquiridas que se incluir?n en la respuesta o pedido.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoDTOBuilder entradas(List<EntradaAdquiridaDTO> entradas) {
            this.entradas = entradas;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public PedidoDTO build() {
            return new PedidoDTO(id, usuarioId, lineas, fechaCompra, importeTotal, estado, entradas);
        }
    }
}
