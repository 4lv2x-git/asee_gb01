package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.EntradaAdquiridaDTO;

/**
 * Contrato del servicio Entrada.
 */
public interface EntradaService {

    /**
     * Obtiene la operación de entrada por identificador.
     *
     * @param entradaId Identificador de la entrada que se consulta o cuya cancelaci?n se solicita.
     * @param usuarioId identificador del usuario.
     *
     * @return resultado de la operación de las operaciones sobre entradas.
     */
    EntradaAdquiridaDTO obtenerEntradaPorId(String entradaId, String usuarioId);

    /**
     * Solicita la cancelación del pedido indicado.
     *
     * @param entradaId Identificador de la entrada que se consulta o cuya cancelaci?n se solicita.
     * @param usuarioId identificador del usuario.
     *
     * @return resultado de la operación de las operaciones sobre entradas.
     */
    EntradaAdquiridaDTO solicitarCancelacion(String entradaId, String usuarioId);
}
