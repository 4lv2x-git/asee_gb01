package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Datos modificables de un producto del inventario.
 */
@Schema(description = "Campos modificables de un producto")
public class ProductoActualizacionDTO {

    @Size(min = 1, message = "El nombre no puede estar vacío si se proporciona")
    @Schema(description = "Nuevo nombre comercial del producto", example = "Entrada VIP - Subsonic Day 1")
    private String nombre;

    @Schema(description = "Nueva descripción del producto", example = "Acceso VIP con consumición incluida")
    private String descripcion;

    @Min(value = 0, message = "El precio no puede ser negativo")
    @Schema(description = "Nuevo precio unitario del producto", example = "75.00")
    private Double precio;

    @Schema(description = "Nuevo tipo de producto (entrada, pase, merchandising)", example = "entrada")
    private String tipo;

    /**
     * Crea una instancia de {@code ProductoActualizacionDTO} con los valores especificados.
     */
    public ProductoActualizacionDTO() {
    }

    /**
     * Crea una instancia de {@code ProductoActualizacionDTO} con los valores especificados.
     *
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     * @param descripcion Descripci?n del producto o servicio que se registra.
     * @param precio Precio unitario del producto expresado en la moneda configurada.
     * @param tipo Tipo o categor?a del recurso que se consulta o configura.
     */
    public ProductoActualizacionDTO(String nombre, String descripcion, Double precio, String tipo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.tipo = tipo;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static ProductoActualizacionDTOBuilder builder() {
        return new ProductoActualizacionDTOBuilder();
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
     * Componente de la aplicación responsable de los datos para actualizar un producto.
     */
    public static class ProductoActualizacionDTOBuilder {
        private String nombre;
        private String descripcion;
        private Double precio;
        private String tipo;

        /**
         * Establece el valor de nombre en el objeto que se construirá.
         *
         * @param nombre Nombre visible de la cuenta, producto o recurso.
         *
         * @return generador fluido con la configuración actual.
         */
        public ProductoActualizacionDTOBuilder nombre(String nombre) {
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
        public ProductoActualizacionDTOBuilder descripcion(String descripcion) {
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
        public ProductoActualizacionDTOBuilder precio(Double precio) {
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
        public ProductoActualizacionDTOBuilder tipo(String tipo) {
            this.tipo = tipo;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public ProductoActualizacionDTO build() {
            return new ProductoActualizacionDTO(nombre, descripcion, precio, tipo);
        }
    }
}
