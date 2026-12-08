package com.subsonicfestival.inventory.entity;

import jakarta.persistence.*;

/**
 * Componente de la aplicación responsable de una línea de un pedido.
 */
@Entity
@Table(name = "lineas_pedido")
public class LineaPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(name = "producto_id", nullable = false, length = 100)
    private String productoId;

    @Column(name = "nombre_producto", length = 200)
    private String nombreProducto;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", nullable = false)
    private Double precioUnitario;

    @Column(name = "subtotal", nullable = false)
    private Double subtotal;

    @Column(name = "evento_id", length = 100)
    private String eventoId;

    @Column(name = "pase_id", length = 100)
    private String paseId;

    /**
     * Crea una instancia de {@code LineaPedido} con los valores especificados.
     */
    public LineaPedido() {
    }

    /**
     * Crea una instancia de {@code LineaPedido} con los valores especificados.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param pedido Pedido cuyos datos se consultan o modifican.
     * @param productoId identificador del producto.
     * @param nombreProducto Nombre comercial que se asigna al producto.
     * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
     * @param precioUnitario Precio de una unidad del producto en el pedido.
     * @param subtotal Importe de la l?nea antes de sumar el resto de conceptos.
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     */
    public LineaPedido(Long id, Pedido pedido, String productoId, String nombreProducto, Integer cantidad, Double precioUnitario, Double subtotal, String eventoId, String paseId) {
        this.id = id;
        this.pedido = pedido;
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
    public static LineaPedidoBuilder builder() {
        return new LineaPedidoBuilder();
    }

    /**
     * Devuelve el valor de identificador.
     *
     * @return valor correspondiente a identificador.
     */
    public Long getId() {
        return id;
    }

    /**
     * Establece el valor de identificador.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     */
    public void setId(Long id) {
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
    public static class LineaPedidoBuilder {
        private Long id;
        private Pedido pedido;
        private String productoId;
        private String nombreProducto;
        private Integer cantidad;
        private Double precioUnitario;
        private Double subtotal;
        private String eventoId;
        private String paseId;

        /**
         * Establece el valor de identificador en el objeto que se construirá.
         *
         * @param id Identificador del recurso que se consulta, crea o modifica.
         *
         * @return generador fluido con la configuración actual.
         */
        public LineaPedidoBuilder id(Long id) {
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
        public LineaPedidoBuilder pedido(Pedido pedido) {
            this.pedido = pedido;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del producto para configurar el objeto.
         *
         * @param productoId identificador del producto.
         *
         * @return generador fluido configurado para la instancia.
         */
        public LineaPedidoBuilder productoId(String productoId) {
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
        public LineaPedidoBuilder nombreProducto(String nombreProducto) {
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
        public LineaPedidoBuilder cantidad(Integer cantidad) {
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
        public LineaPedidoBuilder precioUnitario(Double precioUnitario) {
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
        public LineaPedidoBuilder subtotal(Double subtotal) {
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
        public LineaPedidoBuilder eventoId(String eventoId) {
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
        public LineaPedidoBuilder paseId(String paseId) {
            this.paseId = paseId;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public LineaPedido build() {
            return new LineaPedido(id, pedido, productoId, nombreProducto, cantidad, precioUnitario, subtotal, eventoId, paseId);
        }
    }
}
