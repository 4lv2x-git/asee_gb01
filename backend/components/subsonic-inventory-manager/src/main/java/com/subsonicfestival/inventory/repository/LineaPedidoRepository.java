package com.subsonicfestival.inventory.repository;

import com.subsonicfestival.inventory.entity.LineaPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de acceso a LineaPedido.
 */
@Repository
public interface LineaPedidoRepository extends JpaRepository<LineaPedido, Long> {

    /**
     * Busca la operación de por pedido identificador.
     *
     * @param pedidoId identificador del pedido.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    List<LineaPedido> findByPedidoId(String pedidoId);

    /**
     * Comprueba la operación de por producto identificador.
     *
     * @param productoId identificador del producto.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    boolean existsByProductoId(String productoId);
}
