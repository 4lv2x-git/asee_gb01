package com.subsonicfestival.inventory.entity;

import jakarta.persistence.*;

/**
 * Componente de la aplicación responsable de producto.
 */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @Column(name = "id", nullable = false, length = 100)
    private String id;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @Column(name = "precio", nullable = false)
    private Double precio;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 50)
    private TipoProducto tipo;

    @Column(name = "stock_disponible", nullable = false)
    private Integer stockDisponible;

    @Column(name = "propietario_id", length = 100)
    private String propietarioId;

    @Column(name = "empresa_proveedor", length = 200)
    private String empresaProveedor;

    /**
     * Crea una instancia de {@code Producto} con los valores especificados.
     */
    public Producto() {
    }

    /**
     * Crea una instancia de {@code Producto} con los valores especificados.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     * @param descripcion Descripci?n del producto o servicio que se registra.
     * @param precio Precio unitario del producto expresado en la moneda configurada.
     * @param tipo Tipo o categor?a del recurso que se consulta o configura.
     * @param stockDisponible Unidades del producto disponibles para la venta.
     */
    public Producto(String id, String nombre, String descripcion, Double precio, TipoProducto tipo, Integer stockDisponible) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.tipo = tipo;
        this.stockDisponible = stockDisponible;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static ProductoBuilder builder() {
        return new ProductoBuilder();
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
     * Devuelve el valor de nombre.
     *
     * @return valor correspondiente a nombre.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el valor de nombre.
     *
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve el valor de descripción.
     *
     * @return valor correspondiente a descripción.
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Establece el valor de descripción.
     *
     * @param descripcion Descripci?n del producto o servicio que se registra.
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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
     * Devuelve el valor de tipo.
     *
     * @return valor correspondiente a tipo.
     */
    public TipoProducto getTipo() {
        return tipo;
    }

    /**
     * Establece el valor de tipo.
     *
     * @param tipo Tipo o categor?a del recurso que se consulta o configura.
     */
    public void setTipo(TipoProducto tipo) {
        this.tipo = tipo;
    }

    /**
     * Devuelve el valor de stock disponible.
     *
     * @return valor correspondiente a stock disponible.
     */
    public Integer getStockDisponible() {
        return stockDisponible;
    }

    /**
     * Establece el valor de stock disponible.
     *
     * @param stockDisponible Unidades del producto disponibles para la venta.
     */
    public void setStockDisponible(Integer stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    /**
     * Devuelve el valor de identificador del propietario.
     *
     * @return valor correspondiente a identificador del propietario.
     */
    public String getPropietarioId() {
        return propietarioId;
    }

    /**
     * Establece el valor de identificador del propietario.
     *
     * @param propietarioId identificador del propietario.
     */
    public void setPropietarioId(String propietarioId) {
        this.propietarioId = propietarioId;
    }

    /**
     * Devuelve el valor de empresa proveedora.
     *
     * @return valor correspondiente a empresa proveedora.
     */
    public String getEmpresaProveedor() {
        return empresaProveedor;
    }

    /**
     * Establece el valor de empresa proveedora.
     *
     * @param empresaProveedor Nombre de la empresa asociada al proveedor del producto.
     */
    public void setEmpresaProveedor(String empresaProveedor) {
        this.empresaProveedor = empresaProveedor;
    }

    /**
     * Componente de la aplicación responsable de producto.
     */
    public static class ProductoBuilder {
        private String id;
        private String nombre;
        private String descripcion;
        private Double precio;
        private TipoProducto tipo;
        private Integer stockDisponible;
        private String propietarioId;
        private String empresaProveedor;

        /**
         * Establece el valor de identificador en el objeto que se construirá.
         *
         * @param id Identificador del recurso que se consulta, crea o modifica.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoBuilder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * Establece el valor de nombre en el objeto que se construirá.
         *
         * @param nombre Nombre visible de la cuenta, producto o recurso.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoBuilder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        /**
         * Establece el valor de descripción en el objeto que se construirá.
         *
         * @param descripcion Descripci?n del producto o servicio que se registra.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoBuilder descripcion(String descripcion) {
            this.descripcion = descripcion;
            return this;
        }

        /**
         * Establece el valor de precio en el objeto que se construirá.
         *
         * @param precio Precio unitario del producto expresado en la moneda configurada.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoBuilder precio(Double precio) {
            this.precio = precio;
            return this;
        }

        /**
         * Establece el valor de tipo en el objeto que se construirá.
         *
         * @param tipo Tipo o categor?a del recurso que se consulta o configura.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoBuilder tipo(TipoProducto tipo) {
            this.tipo = tipo;
            return this;
        }

        /**
         * Establece el valor de stock disponible en el objeto que se construirá.
         *
         * @param stockDisponible Unidades del producto disponibles para la venta.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoBuilder stockDisponible(Integer stockDisponible) {
            this.stockDisponible = stockDisponible;
            return this;
        }

        /**
         * Asigna el valor indicado a identificador del propietario para configurar el objeto.
         *
         * @param propietarioId identificador del propietario.
         *
         * @return generador fluido configurado para la instancia.
         */
        public ProductoBuilder propietarioId(String propietarioId) {
            this.propietarioId = propietarioId;
            return this;
        }

        /**
         * Establece el valor de empresa proveedora en el objeto que se construirá.
         *
         * @param empresaProveedor Nombre de la empresa asociada al proveedor del producto.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoBuilder empresaProveedor(String empresaProveedor) {
            this.empresaProveedor = empresaProveedor;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public Producto build() {
            Producto producto = new Producto(id, nombre, descripcion, precio, tipo, stockDisponible);
            producto.setPropietarioId(propietarioId);
            producto.setEmpresaProveedor(empresaProveedor);
            return producto;
        }
    }
}
