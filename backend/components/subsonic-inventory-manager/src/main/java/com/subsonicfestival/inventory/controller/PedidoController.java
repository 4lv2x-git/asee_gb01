package com.subsonicfestival.inventory.controller;

import com.subsonicfestival.inventory.config.UserContextHelper;
import com.subsonicfestival.inventory.dto.PedidoCreacionDTO;
import com.subsonicfestival.inventory.dto.PedidoDTO;
import com.subsonicfestival.inventory.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador web de Pedido.
 */
@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "Creación y consulta de pedidos asociados al cliente autenticado")
@SecurityRequirement(name = "OAuth2")
public class PedidoController {

    private final PedidoService pedidoService;
    private final UserContextHelper userContextHelper;

    /**
     * Crea una instancia de {@code PedidoController} con los valores especificados.
     *
     * @param pedidoService Servicio de dominio que crea y consulta pedidos.
     * @param userContextHelper Componente que valida el token y resuelve el contexto del usuario.
     */
    public PedidoController(PedidoService pedidoService, UserContextHelper userContextHelper) {
        this.pedidoService = pedidoService;
        this.userContextHelper = userContextHelper;
    }

    //POST /pedidos
    /**
     * Crea un pedido con las líneas y cantidades solicitadas.
     *
     * @param pedidoCreacionDTO Datos de las l?neas y cantidades que se solicitan para crear el pedido.
     * @param request solicitud HTTP asociada a la operación.
     *
     * @return Respuesta HTTP con el pedido creado.
     */
    @PostMapping
    @Operation(summary = "Crear un pedido",
            description = "Crea un pedido a partir de los productos seleccionados por el cliente.")
    public ResponseEntity<PedidoDTO> crearPedido(
            @Valid @RequestBody PedidoCreacionDTO pedidoCreacionDTO,
            HttpServletRequest request) {
        String usuarioId = userContextHelper.obtenerUsuarioOpcional(request, "usr-cliente-001");
        PedidoDTO creado = pedidoService.crearPedido(usuarioId, pedidoCreacionDTO);
        return new ResponseEntity<>(creado, HttpStatus.CREATED);
    }

    //GET /pedidos
    /**
     * Recupera el historial de pedidos del usuario identificado por la sesión.
     *
     * @param request solicitud HTTP desde la que se obtiene el token del usuario
     * @return respuesta HTTP correcta con los pedidos asociados a ese usuario
     */
    @GetMapping
    @Operation(summary = "Consultar los pedidos del cliente autenticado",
            description = "Devuelve el historial de pedidos asociado al usuario de la sesión.")
    public ResponseEntity<List<PedidoDTO>> listarPedidos(HttpServletRequest request) {
        String usuarioId = userContextHelper.obtenerUsuarioOpcional(request, "usr-cliente-001");
        List<PedidoDTO> pedidos = pedidoService.listarPedidosUsuario(usuarioId);
        return ResponseEntity.ok(pedidos);
    }

    //GET /pedidos/{pedido_id}
    /**
     * Obtiene el pedido asociado al identificador indicado.
     *
     * @param pedidoId identificador del pedido.
     * @param request solicitud HTTP asociada a la operación.
     *
     * @return Respuesta HTTP con el pedido solicitado.
     */
    @GetMapping("/{pedido_id}")
    @Operation(summary = "Consultar el detalle de un pedido propio",
            description = "Devuelve un pedido concreto del cliente autenticado.")
    public ResponseEntity<PedidoDTO> obtenerPedidoPorId(
            @Parameter(description = "Identificador único del pedido", required = true)
            @PathVariable("pedido_id") String pedidoId,
            HttpServletRequest request) {
        String usuarioId = userContextHelper.obtenerUsuarioOpcional(request, "usr-cliente-001");
        PedidoDTO pedido = pedidoService.obtenerPedidoPorId(pedidoId, usuarioId);
        return ResponseEntity.ok(pedido);
    }

    //POST /pedidos/{pedido_id}/cancelacion
    /**
     * Solicita la cancelación del pedido indicado por su propietario.
     *
     * @param pedidoId identificador del pedido.
     * @param request solicitud HTTP asociada a la operación.
     *
     * @return Respuesta HTTP con el pedido y su estado de cancelaci?n actualizado.
     */
    @PostMapping("/{pedido_id}/cancelacion")
    @Operation(summary = "Solicitar la cancelación de un pedido",
            description = "Registra una solicitud de cancelación para un pedido del cliente autenticado.")
    public ResponseEntity<PedidoDTO> solicitarCancelacionPedido(
            @Parameter(description = "Identificador único del pedido", required = true)
            @PathVariable("pedido_id") String pedidoId,
            HttpServletRequest request) {
        String usuarioId = userContextHelper.obtenerUsuarioOpcional(request, "usr-cliente-001");
        PedidoDTO pedido = pedidoService.solicitarCancelacionPedido(pedidoId, usuarioId);
        return ResponseEntity.ok(pedido);
    }
}
