package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.PedidoCreacionDTO;
import com.subsonicfestival.inventory.dto.PedidoDTO;

import java.util.List;

/**
 * Contrato del servicio Pedido.
 */
public interface PedidoService {

    /**
     * Crea un pedido con las líneas y cantidades solicitadas.
     *
     * @param usuarioId identificador del usuario.
     * @param pedidoCreacionDTO Datos de las l?neas y cantidades que se solicitan para crear el pedido.
     *
     * @return resultado de la operación de las operaciones sobre pedidos.
     */
    PedidoDTO crearPedido(String usuarioId, PedidoCreacionDTO pedidoCreacionDTO);

    /**
     * Lista los pedidos asociados al usuario indicado.
     *
     * @param usuarioId identificador del usuario.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    List<PedidoDTO> listarPedidosUsuario(String usuarioId);

    /**
     * Obtiene el pedido asociado al identificador indicado.
     *
     * @param pedidoId identificador del pedido.
     * @param usuarioId identificador del usuario.
     *
     * @return resultado de la operación de las operaciones sobre pedidos.
     */
    PedidoDTO obtenerPedidoPorId(String pedidoId, String usuarioId);

    /**
     * Solicita la cancelación del pedido indicado por su propietario.
     *
     * @param pedidoId identificador del pedido.
     * @param usuarioId identificador del usuario.
     *
     * @return resultado de la operación de las operaciones sobre pedidos.
     */
    PedidoDTO solicitarCancelacionPedido(String pedidoId, String usuarioId);
}
