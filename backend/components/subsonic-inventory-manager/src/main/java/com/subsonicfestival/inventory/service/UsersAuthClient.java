package com.subsonicfestival.inventory.service;

/**
 * Contrato para consultar la identidad y los roles en el servicio de usuarios.
 */
public interface UsersAuthClient {

    /**
     * Comprueba si el usuario existe, está activo y tiene el rol de cliente.
     *
     * @param userId identificador del usuario consultado.
     * @return {@code true} si la cuenta activa tiene rol de cliente.
     */
    boolean esCliente(String userId);
}
