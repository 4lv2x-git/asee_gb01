package com.subsonicfestival.frontend.web;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente de solo lectura del microservicio {@code subsonic-inventory-manager}.
 */
@Service
public class InventarioClient {

    private static final String SERVICIO_NO_DISPONIBLE =
            "No se pudo cargar la información de productos. Inténtalo de nuevo más tarde.";

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public InventarioClient(RestTemplate restTemplate,
                            @Value("${gateway.inventory-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = sinBarraFinal(baseUrl);
    }

    public List<Producto> listar() {
        try {
            Producto[] productos = restTemplate.getForObject(
                    baseUrl + "/inventario/productos", Producto[].class);
            return productos == null ? List.of() : Arrays.asList(productos);
        } catch (RestClientException ex) {
            throw new ServicioExternoException(SERVICIO_NO_DISPONIBLE, ex);
        }
    }

    public List<Producto> listarPropios(String token) {
        try {
            ResponseEntity<Producto[]> response = restTemplate.exchange(
                    baseUrl + "/inventario/productos/mios",
                    HttpMethod.GET,
                    new HttpEntity<>(cabeceras(token)),
                    Producto[].class);
            Producto[] productos = response.getBody();
            return productos == null ? List.of() : Arrays.asList(productos);
        } catch (RestClientException ex) {
            throw new ServicioExternoException(SERVICIO_NO_DISPONIBLE, ex);
        }
    }

    public Producto crearProducto(String token, ProductoCreacion producto) {
        try {
            return restTemplate.postForObject(
                    baseUrl + "/inventario/productos",
                    new HttpEntity<>(producto, cabeceras(token)),
                    Producto.class);
        } catch (RestClientException ex) {
            throw new ServicioExternoException(mensajeDeError(ex), ex);
        }
    }

    public void eliminarProducto(String token, String id) {
        try {
            restTemplate.exchange(
                    baseUrl + "/inventario/productos/{id}",
                    HttpMethod.DELETE,
                    new HttpEntity<>(cabeceras(token)),
                    Void.class,
                    id);
        } catch (RestClientException ex) {
            throw new ServicioExternoException(mensajeDeError(ex), ex);
        }
    }

    private static HttpHeaders cabeceras(String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null && !token.isBlank()) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    private static String mensajeDeError(RestClientException exception) {
        if (exception instanceof org.springframework.web.client.RestClientResponseException response) {
            return switch (response.getStatusCode().value()) {
                case 401 -> "Tu sesión ha caducado. Vuelve a iniciar sesión.";
                case 403 -> "No tienes permiso para gestionar este producto.";
                case 409 -> "El producto ya está asociado a un pedido y no se puede eliminar.";
                default -> SERVICIO_NO_DISPONIBLE;
            };
        }
        return SERVICIO_NO_DISPONIBLE;
    }

    private static String sinBarraFinal(String url) {
        return url != null && url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public record Producto(
            String id,
            String nombre,
            String descripcion,
            Double precio,
            String tipo,
            Integer stockDisponible) {
    }

    public record ProductoCreacion(
            String nombre,
            String descripcion,
            Double precio,
            String tipo,
            Integer stockDisponible) {
    }
}
