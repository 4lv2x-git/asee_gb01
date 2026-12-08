package com.subsonicfestival.frontend.web;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente de solo lectura del microservicio {@code service-festivals}.
 */
@Service
public class EventosClient {

    private static final String SERVICIO_NO_DISPONIBLE =
            "No se pudo contactar con el servicio de festivales. Comprueba que service-festivals está en marcha.";

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public EventosClient(RestTemplate restTemplate,
                         @Value("${gateway.events-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = sinBarraFinal(baseUrl);
    }

    public List<Evento> listar() {
        try {
            PaginaEventos pagina = restTemplate.getForObject(
                    baseUrl + "/eventos?page=1&limit=100", PaginaEventos.class);
            if (pagina == null || pagina.data() == null) {
                return List.of();
            }
            return List.copyOf(pagina.data());
        } catch (RestClientException ex) {
            throw new ServicioExternoException(SERVICIO_NO_DISPONIBLE, ex);
        }
    }

    public Evento crear(String token, EventoCreacion evento) {
        try {
            return restTemplate.exchange(
                    baseUrl + "/eventos",
                    HttpMethod.POST,
                    solicitudAutenticada(token, evento),
                    Evento.class).getBody();
        } catch (RestClientException ex) {
            throw new ServicioExternoException(SERVICIO_NO_DISPONIBLE, ex);
        }
    }

    public Evento cambiarEstado(String id, String estado, String token) {
        try {
            ResponseEntity<Evento> response = restTemplate.exchange(
                    baseUrl + "/eventos/" + id,
                    HttpMethod.PUT,
                    solicitudAutenticada(token, Map.of("estado", estado)),
                    Evento.class);
            return response.getBody();
        } catch (RestClientException ex) {
            throw new ServicioExternoException(SERVICIO_NO_DISPONIBLE, ex);
        }
    }

    public void eliminar(String id, String token) {
        try {
            restTemplate.exchange(
                    baseUrl + "/eventos/{id}",
                    HttpMethod.DELETE,
                    solicitudAutenticada(token, null),
                    Void.class,
                    id);
        } catch (RestClientException ex) {
            throw new ServicioExternoException(SERVICIO_NO_DISPONIBLE, ex);
        }
    }

    private static HttpEntity<?> solicitudAutenticada(String token, Object cuerpo) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Se necesita una sesión de gestor para administrar festivales.");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(cuerpo, headers);
    }

    private static String sinBarraFinal(String url) {
        return url != null && url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public record PaginaEventos(List<Evento> data, Paginacion paginacion) {
    }

    public record Paginacion(Integer page, Integer limit, Integer total, Integer totalPages) {
    }

    public record Evento(
            String id,
            String nombre,
            String descripcion,
            String fechaInicio,
            String fechaFin,
            Ubicacion ubicacion,
            String imagenUrl,
            String estado,
            Integer aforo) {
    }

    public record Ubicacion(
            String nombre,
            String direccion,
            String ciudad,
            String pais,
            Double latitud,
            Double longitud) {
    }

    public record EventoCreacion(
            String nombre,
            String descripcion,
            String fechaInicio,
            String fechaFin,
            Ubicacion ubicacion,
            String imagenUrl,
            String estado,
            Integer aforo) {}
}
