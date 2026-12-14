package com.subsonicfestival.inventory.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente de la aplicación responsable de pedido.
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "usuario_id", nullable = false, length = 100)
    private String usuarioId;

    @Column(name = "fecha_compra", nullable = false)
    private LocalDateTime fechaCompra;

    @Column(name = "importe_total", nullable = false)
    private Double importeTotal;

    @Column(name = "estado", nullable = false, length = 50)
    private String estado;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LineaPedido> lineas = new ArrayList<>();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<EntradaAdquirida> entradas = new ArrayList<>();

    /**
     * Crea una instancia de {@code Pedido} con los valores especificados.
     */
    public Pedido() {
    }

    /**
     * Crea una instancia de {@code Pedido} con los valores especificados.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param usuarioId identificador del usuario.
     * @param fechaCompra Fecha en que se registra la compra.
     * @param importeTotal Importe total calculado para el pedido.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param lineas L?neas de producto que componen el pedido.
     * @param entradas Entradas adquiridas que se incluir?n en la respuesta o pedido.
     */
    public Pedido(String id, String usuarioId, LocalDateTime fechaCompra, Double importeTotal, String estado, List<LineaPedido> lineas, List<EntradaAdquirida> entradas) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.fechaCompra = fechaCompra;
        this.importeTotal = importeTotal;
        this.estado = estado;
        if (lineas != null) {
            this.lineas = lineas;
        }
        if (entradas != null) {
            this.entradas = entradas;
        }
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static PedidoBuilder builder() {
        return new PedidoBuilder();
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
     * Devuelve el valor de lineas.
     *
     * @return valor correspondiente a lineas.
     */
    public List<LineaPedido> getLineas() {
        return lineas;
    }

    /**
     * Establece el valor de lineas.
     *
     * @param lineas L?neas de producto que componen el pedido.
     */
    public void setLineas(List<LineaPedido> lineas) {
        this.lineas = lineas != null ? lineas : new ArrayList<>();
    }

    /**
     * Devuelve el valor de entradas.
     *
     * @return valor correspondiente a entradas.
     */
    public List<EntradaAdquirida> getEntradas() {
        return entradas;
    }

    /**
     * Establece el valor de entradas.
     *
     * @param entradas Entradas adquiridas que se incluir?n en la respuesta o pedido.
     */
    public void setEntradas(List<EntradaAdquirida> entradas) {
        this.entradas = entradas != null ? entradas : new ArrayList<>();
    }

    /**
     * Añade la operación de línea.
     *
     * @param linea L?nea del pedido que se procesa.
     */
    public void addLinea(LineaPedido linea) {
        lineas.add(linea);
        linea.setPedido(this);
    }

    /**
     * Añade la operación de entrada.
     *
     * @param entrada Entrada adquirida que se consulta o actualiza.
     */
    public void addEntrada(EntradaAdquirida entrada) {
        entradas.add(entrada);
        entrada.setPedido(this);
    }

    /**
     * Componente de la aplicación responsable de pedido.
     */
    public static class PedidoBuilder {
        private String id;
        private String usuarioId;
        private LocalDateTime fechaCompra;
        private Double importeTotal;
        private String estado;
        private List<LineaPedido> lineas = new ArrayList<>();
        private List<EntradaAdquirida> entradas = new ArrayList<>();

        /**
         * Establece el valor de identificador en el objeto que se construirá.
         *
         * @param id Identificador del recurso que se consulta, crea o modifica.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoBuilder id(String id) {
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
        public PedidoBuilder usuarioId(String usuarioId) {
            this.usuarioId = usuarioId;
            return this;
        }

        /**
         * Establece el valor de fecha compra en el objeto que se construirá.
         *
         * @param fechaCompra Fecha en que se registra la compra.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoBuilder fechaCompra(LocalDateTime fechaCompra) {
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
        public PedidoBuilder importeTotal(Double importeTotal) {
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
        public PedidoBuilder estado(String estado) {
            this.estado = estado;
            return this;
        }

        /**
         * Establece el valor de lineas en el objeto que se construirá.
         *
         * @param lineas L?neas de producto que componen el pedido.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoBuilder lineas(List<LineaPedido> lineas) {
            this.lineas = lineas != null ? lineas : new ArrayList<>();
            return this;
        }

        /**
         * Establece el valor de entradas en el objeto que se construirá.
         *
         * @param entradas Entradas adquiridas que se incluir?n en la respuesta o pedido.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoBuilder entradas(List<EntradaAdquirida> entradas) {
            this.entradas = entradas != null ? entradas : new ArrayList<>();
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public Pedido build() {
            return new Pedido(id, usuarioId, fechaCompra, importeTotal, estado, lineas, entradas);
        }
    }
}
