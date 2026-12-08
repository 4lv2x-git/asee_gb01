package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Datos de un producto del inventario.
 */
@Schema(description = "Representación de un producto en catálogo y su stock")
public class ProductoDTO {

    @NotBlank
    @Schema(description = "Identificador único del producto", example = "prod-001")
    private String id;

    @NotBlank
    @Schema(description = "Nombre comercial del producto", example = "Entrada General - Subsonic Day 1")
    private String nombre;

    @Schema(description = "Descripción del producto", example = "Acceso general para el primer día del festival")
    private String descripcion;

    @NotNull
    @Min(0)
    @Schema(description = "Precio unitario del producto", example = "45.50")
    private Double precio;

    @NotBlank
    @Schema(description = "Tipo de producto (entrada, pase, merchandising)", example = "entrada")
    private String tipo;

    @NotNull
    @Min(0)
    @Schema(description = "Unidades disponibles para la venta", example = "100")
    private Integer stockDisponible;

    @Schema(description = "Nombre público de la empresa proveedora")
    private String empresaProveedor;

    /**
     * Crea una instancia de {@code ProductoDTO} con los valores especificados.
     */
    public ProductoDTO() {
    }

    /**
     * Crea una instancia de {@code ProductoDTO} con los valores especificados.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     * @param descripcion Descripci?n del producto o servicio que se registra.
     * @param precio Precio unitario del producto expresado en la moneda configurada.
     * @param tipo Tipo o categor?a del recurso que se consulta o configura.
     * @param stockDisponible Unidades del producto disponibles para la venta.
     */
    public ProductoDTO(String id, String nombre, String descripcion, Double precio, String tipo, Integer stockDisponible) {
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
    public static ProductoDTOBuilder builder() {
        return new ProductoDTOBuilder();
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
    public String getTipo() {
        return tipo;
    }

    /**
     * Establece el valor de tipo.
     *
     * @param tipo Tipo o categor?a del recurso que se consulta o configura.
     */
    public void setTipo(String tipo) {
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
     * Componente de la aplicación responsable de un producto del inventario.
     */
    public static class ProductoDTOBuilder {
        private String id;
        private String nombre;
        private String descripcion;
        private Double precio;
        private String tipo;
        private Integer stockDisponible;
        private String empresaProveedor;

        /**
         * Establece el valor de identificador en el objeto que se construirá.
         *
         * @param id Identificador del recurso que se consulta, crea o modifica.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoDTOBuilder id(String id) {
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
        public ProductoDTOBuilder nombre(String nombre) {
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
        public ProductoDTOBuilder descripcion(String descripcion) {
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
        public ProductoDTOBuilder precio(Double precio) {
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
        public ProductoDTOBuilder tipo(String tipo) {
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
        public ProductoDTOBuilder stockDisponible(Integer stockDisponible) {
            this.stockDisponible = stockDisponible;
            return this;
        }

        /**
         * Establece el valor de empresa proveedora en el objeto que se construirá.
         *
         * @param empresaProveedor Nombre de la empresa asociada al proveedor del producto.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoDTOBuilder empresaProveedor(String empresaProveedor) {
            this.empresaProveedor = empresaProveedor;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public ProductoDTO build() {
            ProductoDTO dto = new ProductoDTO(id, nombre, descripcion, precio, tipo, stockDisponible);
            dto.setEmpresaProveedor(empresaProveedor);
            return dto;
        }
    }
}
