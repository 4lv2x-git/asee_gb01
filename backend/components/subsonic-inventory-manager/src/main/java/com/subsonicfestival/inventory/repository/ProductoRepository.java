package com.subsonicfestival.inventory.repository;

import com.subsonicfestival.inventory.entity.Producto;
import com.subsonicfestival.inventory.entity.TipoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Consultas de persistencia para los productos del inventario.
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {

    /**
     * Busca los productos de un tipo determinado.
     *
     * @param tipo tipo de producto que se desea consultar
     *
     * @return productos del tipo indicado
     */
    List<Producto> findByTipo(TipoProducto tipo);

    /**
     * Busca los productos cuyo stock disponible supera el umbral indicado.
     *
     * @param stock cantidad mínima de stock, sin incluir este valor
     *
     * @return productos con stock disponible superior al umbral
     */
    List<Producto> findByStockDisponibleGreaterThan(Integer stock);

    /**
     * Busca los productos de un tipo cuyo stock disponible supera el umbral indicado.
     *
     * @param tipo tipo de producto que se desea consultar
     * @param stock cantidad mínima de stock, sin incluir este valor
     *
     * @return productos que cumplen ambos criterios
     */
    List<Producto> findByTipoAndStockDisponibleGreaterThan(TipoProducto tipo, Integer stock);

    /**
     * Busca los productos asociados al identificador de su propietario.
     *
     * @param propietarioId identificador del propietario.
     *
     * @return productos del propietario indicado
     */
    List<Producto> findByPropietarioId(String propietarioId);
}
