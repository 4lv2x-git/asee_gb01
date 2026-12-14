package com.subsonicfestival.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Datos necesarios para crear un pedido.
 */
@Schema(description = "Solicitud para crear un nuevo pedido")
public class PedidoCreacionDTO {

    @NotEmpty(message = "El pedido debe contener al menos una línea")
    @Valid
    @Schema(description = "Productos y cantidades seleccionados por el cliente")
    private List<LineaPedidoCreacionDTO> lineas;

    /**
     * Crea una instancia de {@code PedidoCreacionDTO} con los valores especificados.
     */
    public PedidoCreacionDTO() {
    }

    /**
     * Crea una instancia de {@code PedidoCreacionDTO} con los valores especificados.
     *
     * @param lineas L?neas de producto que componen el pedido.
     */
    public PedidoCreacionDTO(List<LineaPedidoCreacionDTO> lineas) {
        this.lineas = lineas;
    }

    /**
     * Crea un generador fluido para configurar la instancia.
     *
     * @return generador fluido con la configuración actual.
     */
    public static PedidoCreacionDTOBuilder builder() {
        return new PedidoCreacionDTOBuilder();
    }

    /**
     * Devuelve el valor de lineas.
     *
     * @return valor correspondiente a lineas.
     */
    public List<LineaPedidoCreacionDTO> getLineas() {
        return lineas;
    }

    /**
     * Establece el valor de lineas.
     *
     * @param lineas L?neas de producto que componen el pedido.
     */
    public void setLineas(List<LineaPedidoCreacionDTO> lineas) {
        this.lineas = lineas;
    }

    /**
     * Componente de la aplicación responsable de los datos para crear un pedido.
     */
    public static class PedidoCreacionDTOBuilder {
        private List<LineaPedidoCreacionDTO> lineas;

        /**
         * Establece el valor de lineas en el objeto que se construirá.
         *
         * @param lineas L?neas de producto que componen el pedido.
         *
         * @return generador fluido con la configuración actual.
         */
        public PedidoCreacionDTOBuilder lineas(List<LineaPedidoCreacionDTO> lineas) {
            this.lineas = lineas;
            return this;
        }

        /**
         * Construye y devuelve el objeto con los valores configurados.
         *
         * @return objeto construido con los valores especificados.
         */
        public PedidoCreacionDTO build() {
            return new PedidoCreacionDTO(lineas);
        }
    }
}
