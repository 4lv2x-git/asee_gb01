package com.subsonicfestival.inventory.service;

/**
 * Cliente para comunicarse con FestivalPase.
 */
public interface FestivalPaseClient {

    /**
     * Obtiene los datos del pase asociado al evento sin comprobar su disponibilidad.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @return datos actuales del pase proporcionados por el servicio de festivales.
     */
    Pase obtenerPase(String eventoId, String paseId);

    /**
     * Obtiene los datos del pase disponible para el evento indicado.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
     *
     * @return resultado de la operación de festival pase.
     */
    Pase obtenerPaseDisponible(String eventoId, String paseId, int cantidad);

    /**
     * Ajusta la operación de stock.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @param operacion Tipo de ajuste de stock que debe aplicar el servicio de festivales.
     * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
     */
    void ajustarStock(String eventoId, String paseId, String operacion, int cantidad);

    /**
     * Datos de un pase de festival y su disponibilidad.
     *
     * @param id identificador de pase.
     * @param eventoId identificador del evento.
     * @param nombre nombre.
     * @param precio precio.
     */
    record Pase(String id, String eventoId, String nombre, Double precio) {
    }
}
