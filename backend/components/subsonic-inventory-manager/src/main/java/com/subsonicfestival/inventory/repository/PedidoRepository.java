package com.subsonicfestival.inventory.repository;

import com.subsonicfestival.inventory.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de acceso a Pedido.
 */
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, String> {

    /**
     * Busca la operación de por usuario identificador orden por fecha compra desc.
     *
     * @param usuarioId identificador del usuario.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    List<Pedido> findByUsuarioIdOrderByFechaCompraDesc(String usuarioId);
}
