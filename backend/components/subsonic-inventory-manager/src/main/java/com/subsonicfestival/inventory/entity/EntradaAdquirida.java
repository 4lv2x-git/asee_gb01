package com.subsonicfestival.inventory.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Componente de la aplicación responsable de una entrada adquirida por un usuario.
 */
@Entity
@Table(name = "entradas_adquiridas")
public class EntradaAdquirida {

    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(name = "usuario_id", nullable = false, length = 100)
    private String usuarioId;

    @Column(name = "producto_id", nullable = false, length = 100)
    private String productoId;

    @Column(name = "evento_id", length = 100)
    private String eventoId;

    @Column(name = "pase_id", length = 100)
    private String paseId;

    @Column(name = "fecha_compra")
    private LocalDateTime fechaCompra;

    @Column(name = "estado", nullable = false, length = 50)
    private String estado;

    /**
     * Crea una instancia de {@code EntradaAdquirida} con los valores especificados.
     */
    public EntradaAdquirida() {
    }

    /**
     * Crea una instancia de {@code EntradaAdquirida} con los valores especificados.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param pedido Pedido cuyos datos se consultan o modifican.
     * @param usuarioId identificador del usuario.
     * @param productoId identificador del producto.
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @param fechaCompra Fecha en que se registra la compra.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     */
    public EntradaAdquirida(String id, Pedido pedido, String usuarioId, String productoId, String eventoId, String paseId, LocalDateTime fechaCompra, String estado) {
        this.id = id;
        this.pedido = pedido;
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
    public static EntradaAdquiridaBuilder builder() {
        return new EntradaAdquiridaBuilder();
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
     * Devuelve el valor de pedido.
     *
     * @return valor correspondiente a pedido.
     */
    public Pedido getPedido() {
        return pedido;
    }

    /**
     * Establece el valor de pedido.
     *
     * @param pedido Pedido cuyos datos se consultan o modifican.
     */
    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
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
    public static class EntradaAdquiridaBuilder {
        private String id;
        private Pedido pedido;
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
        public EntradaAdquiridaBuilder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * Establece el valor de pedido en el objeto que se construirá.
         *
         * @param pedido Pedido cuyos datos se consultan o modifican.
         *
         * @return generador fluido con la configuración actual.
         */
        public EntradaAdquiridaBuilder pedido(Pedido pedido) {
            this.pedido = pedido;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del usuario para configurar el objeto.
         *
         * @param usuarioId identificador del usuario.
         *
         * @return generador fluido configurado para la instancia.
         */
        public EntradaAdquiridaBuilder usuarioId(String usuarioId) {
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
        public EntradaAdquiridaBuilder productoId(String productoId) {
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
        public EntradaAdquiridaBuilder eventoId(String eventoId) {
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
        public EntradaAdquiridaBuilder paseId(String paseId) {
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
        public EntradaAdquiridaBuilder fechaCompra(LocalDateTime fechaCompra) {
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
        public EntradaAdquiridaBuilder estado(String estado) {
            this.estado = estado;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public EntradaAdquirida build() {
            return new EntradaAdquirida(id, pedido, usuarioId, productoId, eventoId, paseId, fechaCompra, estado);
        }
    }
}
