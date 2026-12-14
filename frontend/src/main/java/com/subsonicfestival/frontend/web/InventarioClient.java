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

    /**
     * Crea una instancia de {@code InventarioClient} con los valores especificados.
     *
     * @param restTemplate Cliente HTTP de Spring usado para comunicarse con el servicio remoto.
     * @param baseUrl URL base del servicio remoto.
     */
    public InventarioClient(RestTemplate restTemplate,
                            @Value("${gateway.inventory-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = sinBarraFinal(baseUrl);
    }

    /**
     * Ejecuta la operación de inventario solicitada.
     *
     * @return elementos que cumplen los criterios de consulta.
     *
     * @throws ServicioExternoException si falla la comunicación con el servicio externo.
     */
    public List<Producto> listar() {
        try {
            Producto[] productos = restTemplate.getForObject(
                    baseUrl + "/inventario/productos", Producto[].class);
            return productos == null ? List.of() : Arrays.asList(productos);
        } catch (RestClientException ex) {
            throw new ServicioExternoException(SERVICIO_NO_DISPONIBLE, ex);
        }
    }

    /**
     * Lista la operación de propios.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     *
     * @return elementos que cumplen los criterios de consulta.
     *
     * @throws ServicioExternoException si falla la comunicación con el servicio externo.
     */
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

    /**
     * Crea un producto con los datos proporcionados.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param producto Producto que se consulta, actualiza o elimina.
     *
     * @return resultado de la operación de inventario.
     *
     * @throws ServicioExternoException si falla la comunicación con el servicio externo.
     */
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

    /**
     * Elimina el producto indicado.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param id Identificador del recurso que se consulta, crea o modifica.
     *
     * @throws ServicioExternoException si falla la comunicación con el servicio externo.
     */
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

    /**
     * Ejecuta la operación de inventario solicitada.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     *
     * @return resultado de la operación de inventario.
     */
    private static HttpHeaders cabeceras(String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null && !token.isBlank()) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    /**
     * Gestiona la operación de de error.
     *
     * @param exception Excepci?n cuya informaci?n se transforma o propaga.
     *
     * @return texto resultante de la operación.
     */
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

    /**
     * Elimina la barra final de la ruta indicada, si existe.
     *
     * @param url URL del endpoint remoto al que se env?a la solicitud.
     *
     * @return texto resultante de la operación.
     */
    private static String sinBarraFinal(String url) {
        return url != null && url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    /**
     * Representación de un producto de inventario en la interfaz.
     *
     * @param id identificador de producto.
     * @param nombre nombre.
     * @param descripcion descripción.
     * @param precio precio.
     * @param tipo tipo.
     * @param stockDisponible stock disponible.
     */
    public record Producto(
            String id,
            String nombre,
            String descripcion,
            Double precio,
            String tipo,
            Integer stockDisponible) {
    }

    /**
     * Datos necesarios para crear un producto de inventario.
     *
     * @param nombre nombre.
     * @param descripcion descripción.
     * @param precio precio.
     * @param tipo tipo.
     * @param stockDisponible stock disponible.
     */
    public record ProductoCreacion(
            String nombre,
            String descripcion,
            Double precio,
            String tipo,
            Integer stockDisponible) {
    }
}
