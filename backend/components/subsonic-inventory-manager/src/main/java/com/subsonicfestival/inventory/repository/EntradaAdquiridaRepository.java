package com.subsonicfestival.inventory.repository;

import com.subsonicfestival.inventory.entity.EntradaAdquirida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de acceso a EntradaAdquirida.
 */
@Repository
public interface EntradaAdquiridaRepository extends JpaRepository<EntradaAdquirida, String> {

    /**
     * Busca la operación de por usuario identificador.
     *
     * @param usuarioId identificador del usuario.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    List<EntradaAdquirida> findByUsuarioId(String usuarioId);

    /**
     * Busca la operación de por pedido identificador.
     *
     * @param pedidoId identificador del pedido.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    List<EntradaAdquirida> findByPedidoId(String pedidoId);
}
