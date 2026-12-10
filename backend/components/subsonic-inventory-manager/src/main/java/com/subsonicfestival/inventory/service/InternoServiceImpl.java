package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.ComprobacionPaseDTO;
import com.subsonicfestival.inventory.dto.ComprobacionRolDTO;
import com.subsonicfestival.inventory.exception.ResourceNotFoundException;
import com.subsonicfestival.inventory.exception.ServicioNoDisponibleException;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio de interno.
 */
@Service
public class InternoServiceImpl implements InternoService {

    private final UsersAuthClient usersAuthClient;
    private final FestivalPaseClient festivalPaseClient;

    /**
     * Crea el servicio con los clientes de los microservicios de usuarios y festivales.
     *
     * @param usersAuthClient cliente HTTP del servicio de usuarios.
     * @param festivalPaseClient cliente HTTP del servicio de festivales.
     */
    public InternoServiceImpl(
            UsersAuthClient usersAuthClient,
            FestivalPaseClient festivalPaseClient) {
        this.usersAuthClient = usersAuthClient;
        this.festivalPaseClient = festivalPaseClient;
    }

    /**
     * Verifica la operación de cliente.
     *
     * @param userId Identificador del usuario autenticado al que se asocia la operaci?n.
     *
     * @return resultado de la operación de interno.
     *
     * @throws ResourceNotFoundException si no se encuentra el recurso solicitado.
     */
    @Override
    public ComprobacionRolDTO verificarCliente(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ResourceNotFoundException("USUARIO_NO_ENCONTRADO", "Usuario no encontrado: " + userId);
        }
        boolean esCliente = usersAuthClient.esCliente(userId);

        return ComprobacionRolDTO.builder()
                .usuarioId(userId)
                .esCliente(esCliente)
                .build();
    }

    /**
     * Comprueba la relación entre el evento y el pase solicitados.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     *
     * @return resultado de la operación de interno.
     *
     * @throws ResourceNotFoundException si no se encuentra el recurso solicitado.
     */
    @Override
    public ComprobacionPaseDTO verificarEventoPase(String eventoId, String paseId) {
        if (eventoId == null || eventoId.isBlank() || paseId == null || paseId.isBlank()) {
            throw new ResourceNotFoundException("EVENTO_PASE_NO_ENCONTRADO", "El evento o el pase no existe");
        }

        FestivalPaseClient.Pase pase = festivalPaseClient.obtenerPase(eventoId, paseId);
        if (pase == null) {
            throw new ServicioNoDisponibleException(
                    "El servicio de festivales devolvió una respuesta vacía para el pase");
        }

        return ComprobacionPaseDTO.builder()
                .eventoId(eventoId)
                .paseId(paseId)
                .existe(true)
                .nombrePase(pase.nombre())
                .precio(pase.precio())
                .build();
    }
}
