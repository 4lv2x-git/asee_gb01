package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Datos necesarios para crear un producto.
 */
@Schema(description = "Datos necesarios para registrar un producto")
public class ProductoCreacionDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre comercial del producto", example = "Camiseta Oficial Subsonic Festival")
    private String nombre;

    @Schema(description = "Descripción del producto", example = "Camiseta de algodón 100% con logo del festival")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Schema(description = "Precio unitario del producto", example = "25.00")
    private Double precio;

    @NotBlank(message = "El tipo es obligatorio")
    @Schema(description = "Tipo de producto (entrada, pase, merchandising)", example = "merchandising")
    private String tipo;

    @NotNull(message = "El stock inicial es obligatorio")
    @Min(value = 0, message = "El stock inicial no puede ser negativo")
    @Schema(description = "Stock inicial disponible para la venta", example = "50")
    private Integer stockDisponible;

    /**
     * Crea una instancia de {@code ProductoCreacionDTO} con los valores especificados.
     */
    public ProductoCreacionDTO() {
    }

    /**
     * Crea una instancia de {@code ProductoCreacionDTO} con los valores especificados.
     *
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     * @param descripcion Descripci?n del producto o servicio que se registra.
     * @param precio Precio unitario del producto expresado en la moneda configurada.
     * @param tipo Tipo o categor?a del recurso que se consulta o configura.
     * @param stockDisponible Unidades del producto disponibles para la venta.
     */
    public ProductoCreacionDTO(String nombre, String descripcion, Double precio, String tipo, Integer stockDisponible) {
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
    public static ProductoCreacionDTOBuilder builder() {
        return new ProductoCreacionDTOBuilder();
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
     * Componente de la aplicación responsable de los datos para crear un producto.
     */
    public static class ProductoCreacionDTOBuilder {
        private String nombre;
        private String descripcion;
        private Double precio;
        private String tipo;
        private Integer stockDisponible;

        /**
         * Establece el valor de nombre en el objeto que se construirá.
         *
         * @param nombre Nombre visible de la cuenta, producto o recurso.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoCreacionDTOBuilder nombre(String nombre) {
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
        public ProductoCreacionDTOBuilder descripcion(String descripcion) {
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
        public ProductoCreacionDTOBuilder precio(Double precio) {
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
        public ProductoCreacionDTOBuilder tipo(String tipo) {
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
        public ProductoCreacionDTOBuilder stockDisponible(Integer stockDisponible) {
            this.stockDisponible = stockDisponible;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public ProductoCreacionDTO build() {
            return new ProductoCreacionDTO(nombre, descripcion, precio, tipo, stockDisponible);
        }
    }
}
