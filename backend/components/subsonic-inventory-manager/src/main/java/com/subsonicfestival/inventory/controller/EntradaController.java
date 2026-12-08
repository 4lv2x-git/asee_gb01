package com.subsonicfestival.inventory.controller;

import com.subsonicfestival.inventory.config.UserContextHelper;
import com.subsonicfestival.inventory.dto.EntradaAdquiridaDTO;
import com.subsonicfestival.inventory.service.EntradaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador web de Entrada.
 */
@RestController
@RequestMapping("/entradas")
@Tag(name = "Entradas", description = "Gestión de entradas o pases adquiridos y solicitudes de cancelación")
@SecurityRequirement(name = "OAuth2")
public class EntradaController {

    private final EntradaService entradaService;
    private final UserContextHelper userContextHelper;

    /**
     * Crea una instancia de {@code EntradaController} con los valores especificados.
     *
     * @param entradaService Servicio de dominio que consulta y gestiona entradas adquiridas.
     * @param userContextHelper Componente que valida el token y resuelve el contexto del usuario.
     */
    public EntradaController(EntradaService entradaService, UserContextHelper userContextHelper) {
        this.entradaService = entradaService;
        this.userContextHelper = userContextHelper;
    }

    //GET /entradas {entrada_id}
    /**
     * Obtiene la operación de entrada por identificador.
     *
     * @param entradaId Identificador de la entrada que se consulta o cuya cancelaci?n se solicita.
     * @param request solicitud HTTP asociada a la operación.
     *
     * @return Respuesta HTTP con los datos de la entrada adquirida.
     */
    @GetMapping("/{entrada_id}")
    @Operation(summary = "Consultar una entrada o pase adquirido",
            description = "Devuelve los datos de una entrada o pase asociado al cliente autenticado.")
    public ResponseEntity<EntradaAdquiridaDTO> obtenerEntradaPorId(
            @Parameter(description = "Identificador único de la entrada adquirida", required = true)
            @PathVariable("entrada_id") String entradaId,
            HttpServletRequest request) {
        String usuarioId = userContextHelper.obtenerUsuarioOpcional(request, "usr-cliente-001");
        EntradaAdquiridaDTO entrada = entradaService.obtenerEntradaPorId(entradaId, usuarioId);
        return ResponseEntity.ok(entrada);
    }

    //POST /entradas {entrada_id}/cancelacion
    /**
     * Solicita la cancelación del pedido indicado.
     *
     * @param entradaId Identificador de la entrada que se consulta o cuya cancelaci?n se solicita.
     * @param request solicitud HTTP asociada a la operación.
     *
     * @return Respuesta HTTP con la entrada y el estado de cancelaci?n resultante.
     */
    @PostMapping("/{entrada_id}/cancelacion")
    @Operation(summary = "Solicitar la cancelación de una entrada adquirida",
            description = "Registra una solicitud de cancelación para una entrada o pase comprado.")
    public ResponseEntity<EntradaAdquiridaDTO> solicitarCancelacion(
            @Parameter(description = "Identificador único de la entrada adquirida", required = true)
            @PathVariable("entrada_id") String entradaId,
            HttpServletRequest request) {
        String usuarioId = userContextHelper.obtenerUsuarioOpcional(request, "usr-cliente-001");
        EntradaAdquiridaDTO entrada = entradaService.solicitarCancelacion(entradaId, usuarioId);
        return ResponseEntity.ok(entrada);
    }
}
