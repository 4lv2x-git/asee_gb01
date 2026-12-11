package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.ProductoActualizacionDTO;
import com.subsonicfestival.inventory.dto.ProductoCreacionDTO;
import com.subsonicfestival.inventory.dto.ProductoDTO;

import java.util.List;

/**
 * Contrato del servicio Inventario.
 */
public interface InventarioService {

    /**
     * Crea un producto con los datos proporcionados.
     *
     * @param dto Objeto de transferencia con los datos validados de la solicitud.
     *
     * @return resultado de la operación de las operaciones de inventario.
     */
    ProductoDTO crearProducto(ProductoCreacionDTO dto);
    /**
     * Crea un producto con los datos proporcionados.
     *
     * @param dto Objeto de transferencia con los datos validados de la solicitud.
     * @param propietarioId identificador del propietario.
     *
     * @return resultado de la operación de las operaciones de inventario.
     */
    ProductoDTO crearProducto(ProductoCreacionDTO dto, String propietarioId);
    /**
     * Crea un producto con los datos proporcionados.
     *
     * @param dto Objeto de transferencia con los datos validados de la solicitud.
     * @param propietarioId identificador del propietario.
     * @param empresaProveedor Nombre de la empresa asociada al proveedor del producto.
     *
     * @return resultado de la operación de las operaciones de inventario.
     */
    ProductoDTO crearProducto(ProductoCreacionDTO dto, String propietarioId, String empresaProveedor);

    /**
     * Lista los productos que cumplen los filtros indicados.
     *
     * @param tipo Tipo o categor?a del recurso que se consulta o configura.
     * @param disponible Filtro que limita el resultado a productos disponibles o no disponibles.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    List<ProductoDTO> listarProductos(String tipo, Boolean disponible);

    /**
     * Lista los productos pertenecientes al propietario indicado.
     *
     * @param propietarioId identificador del propietario.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    List<ProductoDTO> listarProductosPropios(String propietarioId);

    /**
     * Comprueba si el producto pertenece al propietario indicado.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param propietarioId identificador del propietario.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    boolean perteneceA(String id, String propietarioId);

    /**
     * Obtiene el producto asociado al identificador indicado.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     *
     * @return resultado de la operación de las operaciones de inventario.
     */
    ProductoDTO obtenerProductoPorId(String id);

    /**
     * Actualiza los datos del producto indicado.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param dto Objeto de transferencia con los datos validados de la solicitud.
     *
     * @return resultado de la operación de las operaciones de inventario.
     */
    ProductoDTO actualizarProducto(String id, ProductoActualizacionDTO dto);

    /**
     * Actualiza el stock disponible del producto indicado.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param nuevoStock Cantidad total de unidades que debe quedar disponible.
     *
     * @return resultado de la operación de las operaciones de inventario.
     */
    ProductoDTO actualizarStock(String id, Integer nuevoStock);

    /**
     * Elimina el producto indicado.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     */
    void eliminarProducto(String id);
}
