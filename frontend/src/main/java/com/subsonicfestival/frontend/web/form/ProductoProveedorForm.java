package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Modelo de datos del formulario ProductoProveedor.
 */
public class ProductoProveedorForm {

    @NotBlank(message = "El nombre del producto es obligatorio.")
    @Size(max = 200, message = "El nombre no puede superar los 200 caracteres.")
    private String nombre;

    @Size(max = 1000, message = "La descripción no puede superar los 1000 caracteres.")
    private String descripcion;

    @NotNull(message = "Indica el precio.")
    @DecimalMin(value = "0.0", message = "El precio no puede ser negativo.")
    private Double precio;

    @NotNull(message = "Indica el stock inicial.")
    @Min(value = 0, message = "El stock no puede ser negativo.")
    private Integer stockDisponible;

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
}
