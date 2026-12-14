package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Cantidad de stock que se asignará a un producto.
 */
@Schema(description = "Solicitud para actualizar el stock disponible de un producto")
public class StockActualizacionDTO {

    @NotNull
    @Min(0)
    @Schema(description = "Nueva cantidad total de stock disponible", example = "150")
    private Integer stockDisponible;

    /**
     * Crea una instancia de {@code StockActualizacionDTO} con los valores especificados.
     */
    public StockActualizacionDTO() {
    }

    /**
     * Crea una instancia de {@code StockActualizacionDTO} con los valores especificados.
     *
     * @param stockDisponible Unidades del producto disponibles para la venta.
     */
    public StockActualizacionDTO(Integer stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static StockActualizacionDTOBuilder builder() {
        return new StockActualizacionDTOBuilder();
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
     * Componente de la aplicación responsable de los datos para actualizar el stock.
     */
    public static class StockActualizacionDTOBuilder {
        private Integer stockDisponible;

        /**
         * Establece el valor de stock disponible en el objeto que se construirá.
         *
         * @param stockDisponible Unidades del producto disponibles para la venta.
         *
         * @return generador fluido con la configuración actual.
         */
        public StockActualizacionDTOBuilder stockDisponible(Integer stockDisponible) {
            this.stockDisponible = stockDisponible;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public StockActualizacionDTO build() {
            return new StockActualizacionDTO(stockDisponible);
        }
    }
}
