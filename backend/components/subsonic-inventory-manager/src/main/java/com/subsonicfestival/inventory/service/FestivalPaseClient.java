package com.subsonicfestival.inventory.service;

public interface FestivalPaseClient {

    Pase obtenerPaseDisponible(String eventoId, String paseId, int cantidad);

    void ajustarStock(String eventoId, String paseId, String operacion, int cantidad);

    record Pase(String id, String eventoId, String nombre, Double precio) {
    }
}
