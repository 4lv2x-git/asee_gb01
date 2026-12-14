package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.EntradaAdquiridaDTO;
import com.subsonicfestival.inventory.entity.EntradaAdquirida;
import com.subsonicfestival.inventory.exception.ConflictException;
import com.subsonicfestival.inventory.exception.ForbiddenException;
import com.subsonicfestival.inventory.exception.ResourceNotFoundException;
import com.subsonicfestival.inventory.repository.EntradaAdquiridaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio de entrada.
 */
@Service
public class EntradaServiceImpl implements EntradaService {

    private final EntradaAdquiridaRepository entradaRepository;

    /**
     * Crea una instancia de {@code EntradaServiceImpl} con los valores especificados.
     *
     * @param entradaRepository Repositorio que consulta y persiste entradas adquiridas.
     */
    public EntradaServiceImpl(EntradaAdquiridaRepository entradaRepository) {
        this.entradaRepository = entradaRepository;
    }

    /**
     * Obtiene la operación de entrada por identificador.
     *
     * @param entradaId Identificador de la entrada que se consulta o cuya cancelaci?n se solicita.
     * @param usuarioId identificador del usuario.
     *
     * @return resultado de la operación de entrada.
     *
     * @throws ForbiddenException si el usuario no tiene permisos para realizar la operación.
     */
    @Override
    @Transactional(readOnly = true)
    public EntradaAdquiridaDTO obtenerEntradaPorId(String entradaId, String usuarioId) {
        EntradaAdquirida entrada = entradaRepository.findById(entradaId)
                .orElseThrow(() -> new ResourceNotFoundException("ENTRADA_NO_ENCONTRADA", "Entrada no encontrada: " + entradaId));

        if (!entrada.getUsuarioId().equals(usuarioId)) {
            throw new ForbiddenException("ENTRADA_NO_PERMANECE_A_USUARIO", "La entrada no pertenece al usuario autenticado");
        }

        return mapToDTO(entrada);
    }

    /**
     * Solicita la cancelación del pedido indicado.
     *
     * @param entradaId Identificador de la entrada que se consulta o cuya cancelaci?n se solicita.
     * @param usuarioId identificador del usuario.
     *
     * @return resultado de la operación de entrada.
     *
     * @throws ConflictException si la operación no es compatible con el estado actual del recurso.
     * @throws ForbiddenException si el usuario no tiene permisos para realizar la operación.
     */
    @Override
    @Transactional
    public EntradaAdquiridaDTO solicitarCancelacion(String entradaId, String usuarioId) {
        EntradaAdquirida entrada = entradaRepository.findById(entradaId)
                .orElseThrow(() -> new ResourceNotFoundException("ENTRADA_NO_ENCONTRADA", "Entrada no encontrada: " + entradaId));

        if (!entrada.getUsuarioId().equals(usuarioId)) {
            throw new ForbiddenException("ENTRADA_NO_PERMANECE_A_USUARIO", "La entrada no pertenece al usuario autenticado");
        }

        if ("CANCELACION_SOLICITADA".equalsIgnoreCase(entrada.getEstado()) || "CANCELADA".equalsIgnoreCase(entrada.getEstado())) {
            throw new ConflictException("CANCELACION_YA_SOLICITADA", "La entrada no puede volver a solicitar su cancelación");
        }

        entrada.setEstado("CANCELACION_SOLICITADA");
        EntradaAdquirida guardada = entradaRepository.save(entrada);

        return mapToDTO(guardada);
    }

    /**
     * Convierte la entidad recibida en su objeto de transferencia.
     *
     * @param e Evento o excepci?n procesados por el m?todo, seg?n su contexto.
     *
     * @return resultado de la operación de entrada.
     */
    private EntradaAdquiridaDTO mapToDTO(EntradaAdquirida e) {
        return EntradaAdquiridaDTO.builder()
                .id(e.getId())
                .pedidoId(e.getPedido() != null ? e.getPedido().getId() : null)
                .usuarioId(e.getUsuarioId())
                .productoId(e.getProductoId())
                .eventoId(e.getEventoId())
                .paseId(e.getPaseId())
                .fechaCompra(e.getFechaCompra())
                .estado(e.getEstado())
                .build();
    }
}
