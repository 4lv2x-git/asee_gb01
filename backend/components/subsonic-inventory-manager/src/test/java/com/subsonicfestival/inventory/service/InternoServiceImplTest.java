package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.ComprobacionPaseDTO;
import com.subsonicfestival.inventory.dto.ComprobacionRolDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InternoServiceImplTest {

    @Test
    void delegatesClientRoleCheckToUsersService() {
        UsersAuthClient usersAuthClient = userId -> "usr-001".equals(userId);
        FestivalPaseClient festivalPaseClient = new FestivalPaseClient() {
            @Override
            public Pase obtenerPase(String eventoId, String paseId) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Pase obtenerPaseDisponible(String eventoId, String paseId, int cantidad) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void ajustarStock(String eventoId, String paseId, String operacion, int cantidad) {
                throw new UnsupportedOperationException();
            }
        };
        InternoServiceImpl internoService = new InternoServiceImpl(usersAuthClient, festivalPaseClient);

        ComprobacionRolDTO result = internoService.verificarCliente("usr-001");

        assertEquals("usr-001", result.getUsuarioId());
        assertTrue(result.getEsCliente());
    }

    @Test
    void returnsPassDetailsObtainedFromFestivalService() {
        UsersAuthClient usersAuthClient = userId -> false;
        FestivalPaseClient festivalPaseClient = new FestivalPaseClient() {
            @Override
            public Pase obtenerPase(String eventoId, String paseId) {
                return new Pase(paseId, eventoId, "Pase real", 120.0);
            }

            @Override
            public Pase obtenerPaseDisponible(String eventoId, String paseId, int cantidad) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void ajustarStock(String eventoId, String paseId, String operacion, int cantidad) {
                throw new UnsupportedOperationException();
            }
        };
        InternoServiceImpl internoService = new InternoServiceImpl(usersAuthClient, festivalPaseClient);

        ComprobacionPaseDTO result = internoService.verificarEventoPase("evento-1", "pase-2");

        assertEquals("evento-1", result.getEventoId());
        assertEquals("pase-2", result.getPaseId());
        assertTrue(result.getExiste());
        assertEquals("Pase real", result.getNombrePase());
        assertEquals(120.0, result.getPrecio());
    }
}
