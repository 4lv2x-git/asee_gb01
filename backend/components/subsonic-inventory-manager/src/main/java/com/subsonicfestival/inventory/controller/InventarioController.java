package com.subsonicfestival.inventory.controller;

import com.subsonicfestival.inventory.dto.ProductoActualizacionDTO;
import com.subsonicfestival.inventory.dto.ProductoCreacionDTO;
import com.subsonicfestival.inventory.dto.ProductoDTO;
import com.subsonicfestival.inventory.dto.StockActualizacionDTO;
import com.subsonicfestival.inventory.config.UserContextHelper;
import com.subsonicfestival.inventory.config.UserContextHelper.UsuarioAutenticado;
import com.subsonicfestival.inventory.exception.ForbiddenException;
import com.subsonicfestival.inventory.exception.BadRequestException;
import com.subsonicfestival.inventory.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@RestController
@RequestMapping("/inventario/productos")
@Tag(name = "Inventario", description = "Consulta y mantenimiento del catálogo de productos y su stock")
public class InventarioController {

    private final InventarioService inventarioService;
    private final UserContextHelper userContextHelper;

    public InventarioController(InventarioService inventarioService, UserContextHelper userContextHelper) {
        this.inventarioService = inventarioService;
        this.userContextHelper = userContextHelper;
    }

    //POST /inventario/productos
    @PostMapping
    @Operation(summary = "Crear un producto",
            description = "Registra un nuevo producto en el catálogo del inventario.")
    public ResponseEntity<ProductoDTO> crearProducto(
            @Valid @RequestBody ProductoCreacionDTO productoCreacionDTO,
            HttpServletRequest request) {
        UsuarioAutenticado usuario = userContextHelper.obtenerContextoAutenticado(request);
        exigirProveedorOGestor(usuario);
        if (usuario.esProveedor() && !"merchandising".equalsIgnoreCase(productoCreacionDTO.getTipo())) {
            throw new ForbiddenException("Los proveedores solo pueden publicar merchandising");
        }
        if (usuario.esProveedor() && (usuario.empresa() == null || usuario.empresa().isBlank())) {
            throw new BadRequestException(
                    "EMPRESA_REQUERIDA", "Completa el nombre de tu empresa en el perfil antes de publicar.");
        }
        String propietarioId = usuario.esProveedor() ? usuario.id() : null;
        String empresa = usuario.esProveedor() ? usuario.empresa() : "Subsonic Festival";
        ProductoDTO creado = inventarioService.crearProducto(productoCreacionDTO, propietarioId, empresa);
        return new ResponseEntity<>(creado, HttpStatus.CREATED);
    }

    @GetMapping("/mios")
    @Operation(summary = "Consultar productos propios",
            description = "Devuelve los productos publicados por el proveedor autenticado.")
    public ResponseEntity<List<ProductoDTO>> listarProductosPropios(HttpServletRequest request) {
        UsuarioAutenticado usuario = userContextHelper.obtenerContextoAutenticado(request);
        exigirProveedorOGestor(usuario);
        List<ProductoDTO> productos = usuario.esGestor()
                ? inventarioService.listarProductos(null, null)
                : inventarioService.listarProductosPropios(usuario.id());
        return ResponseEntity.ok(productos);
    }

    //GET /inventario/productos
    @GetMapping
    @Operation(summary = "Consultar productos y stock disponible",
            description = "Devuelve los productos gestionados por el componente y la cantidad de stock disponible.")
    public ResponseEntity<List<ProductoDTO>> listarProductos(
            @Parameter(description = "Filtra los productos por tipo (entrada, pase, merchandising)")
            @RequestParam(required = false) String tipo,
            @Parameter(description = "Si se indica true, devuelve únicamente productos con stock mayor que cero")
            @RequestParam(required = false) Boolean disponible) {
        List<ProductoDTO> productos = inventarioService.listarProductos(tipo, disponible);
        return ResponseEntity.ok(productos);
    }

    //GET /inventario/productos/{producto_id}
    @GetMapping("/{producto_id}")
    @Operation(summary = "Consultar un producto y su stock",
            description = "Devuelve el detalle de un producto, incluyendo su stock disponible.")
    public ResponseEntity<ProductoDTO> obtenerProductoPorId(
            @Parameter(description = "Identificador único del producto", required = true)
            @PathVariable("producto_id") String productoId) {
        ProductoDTO producto = inventarioService.obtenerProductoPorId(productoId);
        return ResponseEntity.ok(producto);
    }

    //PATCH /inventario/productos/{producto_id}
    @PatchMapping("/{producto_id}")
    @Operation(summary = "Actualizar los datos de un producto",
            description = "Modifica uno o varios datos descriptivos o comerciales de un producto.")
    public ResponseEntity<ProductoDTO> actualizarProducto(
            @Parameter(description = "Identificador único del producto", required = true)
            @PathVariable("producto_id") String productoId,
            @Valid @RequestBody ProductoActualizacionDTO actualizacionDTO,
            HttpServletRequest request) {
        UsuarioAutenticado usuario = userContextHelper.obtenerContextoAutenticado(request);
        exigirPropietarioOGestor(productoId, usuario);
        if (usuario.esProveedor()
                && actualizacionDTO.getTipo() != null
                && !"merchandising".equalsIgnoreCase(actualizacionDTO.getTipo())) {
            throw new ForbiddenException("Los proveedores solo pueden publicar merchandising");
        }
        ProductoDTO actualizado = inventarioService.actualizarProducto(productoId, actualizacionDTO);
        return ResponseEntity.ok(actualizado);
    }

    //DELETE /inventario/productos/{producto_id}
    @DeleteMapping("/{producto_id}")
    @Operation(summary = "Eliminar un producto",
            description = "Elimina un producto del catálogo.")
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "Identificador único del producto", required = true)
            @PathVariable("producto_id") String productoId,
            HttpServletRequest request) {
        UsuarioAutenticado usuario = userContextHelper.obtenerContextoAutenticado(request);
        exigirPropietarioOGestor(productoId, usuario);
        inventarioService.eliminarProducto(productoId);
        return ResponseEntity.noContent().build();
    }

    private void exigirPropietarioOGestor(String productoId, UsuarioAutenticado usuario) {
        exigirProveedorOGestor(usuario);
        if (usuario.esProveedor() && !inventarioService.perteneceA(productoId, usuario.id())) {
            throw new ForbiddenException("Solo puedes gestionar los productos de tu empresa");
        }
    }

    private static void exigirProveedorOGestor(UsuarioAutenticado usuario) {
        if (!usuario.esProveedor() && !usuario.esGestor()) {
            throw new ForbiddenException("Solo un proveedor o gestor puede gestionar el inventario");
        }
    }

    //PATCH /inventario/productos/{producto_id}/stock
    @PatchMapping("/{producto_id}/stock")
    @Operation(summary = "Actualizar el stock disponible de un producto",
            description = "Modifica la cantidad de stock disponible de un producto.")
    public ResponseEntity<ProductoDTO> actualizarStock(
            @Parameter(description = "Identificador único del producto", required = true)
            @PathVariable("producto_id") String productoId,
            @Valid @RequestBody StockActualizacionDTO stockDTO,
            HttpServletRequest request) {
        UsuarioAutenticado usuario = userContextHelper.obtenerContextoAutenticado(request);
        exigirPropietarioOGestor(productoId, usuario);
        ProductoDTO actualizado = inventarioService.actualizarStock(productoId, stockDTO.getStockDisponible());
        return ResponseEntity.ok(actualizado);
    }
}
