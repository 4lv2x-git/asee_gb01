package com.subsonicfestival.frontend.artistsblog;

/**
 * Excepción que representa un error relacionado con artistas y blog API.
 */
public class ArtistsBlogApiException extends RuntimeException {

    /**
     * Crea una instancia de {@code ArtistsBlogApiException} con los valores especificados.
     *
     * @param cause Excepci?n original asociada al error actual.
     */
    public ArtistsBlogApiException(Throwable cause) {
        super("The Artists & Blog service is unavailable.", cause);
    }
}
