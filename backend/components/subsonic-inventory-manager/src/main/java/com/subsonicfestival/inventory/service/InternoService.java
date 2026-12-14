package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.ComprobacionPaseDTO;
import com.subsonicfestival.inventory.dto.ComprobacionRolDTO;

/**
 * Contrato del servicio Interno.
 */
public interface InternoService {

    /**
     * Verifica la operación de cliente.
     *
     * @param userId Identificador del usuario autenticado al que se asocia la operaci?n.
     *
     * @return resultado de la operación de las operaciones internas.
     */
    ComprobacionRolDTO verificarCliente(String userId);

    /**
     * Comprueba la relación entre el evento y el pase solicitados.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     *
     * @return resultado de la operación de las operaciones internas.
     */
    ComprobacionPaseDTO verificarEventoPase(String eventoId, String paseId);
}
