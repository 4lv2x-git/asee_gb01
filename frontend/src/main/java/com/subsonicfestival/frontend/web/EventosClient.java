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

    /**
     * Crea una instancia de {@code EventosClient} con los valores especificados.
     *
     * @param restTemplate Cliente HTTP de Spring usado para comunicarse con el servicio remoto.
     * @param baseUrl URL base del servicio remoto.
     */
    public EventosClient(RestTemplate restTemplate,
                         @Value("${gateway.events-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = sinBarraFinal(baseUrl);
    }

    /**
     * Ejecuta la operación de eventos solicitada.
     *
     * @return elementos que cumplen los criterios de consulta.
     *
     * @throws ServicioExternoException si falla la comunicación con el servicio externo.
     */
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

    /**
     * Crea el recurso a partir de los datos validados del formulario.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param evento Evento cuyos datos o pases se consultan.
     *
     * @return resultado de la operación de eventos.
     *
     * @throws ServicioExternoException si falla la comunicación con el servicio externo.
     */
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

    /**
     * Cambia la operación de estado.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     *
     * @return resultado de la operación de eventos.
     *
     * @throws ServicioExternoException si falla la comunicación con el servicio externo.
     */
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

    /**
     * Ejecuta la operación de eventos solicitada.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     *
     * @throws ServicioExternoException si falla la comunicación con el servicio externo.
     */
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

    /**
     * Gestiona la operación de autenticada.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param cuerpo Cuerpo de la solicitud HTTP que se env?a al servicio remoto.
     *
     * @return resultado de la operación de eventos.
     *
     * @throws IllegalArgumentException si alguno de los argumentos no es válido.
     */
    private static HttpEntity<?> solicitudAutenticada(String token, Object cuerpo) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Se necesita una sesión de gestor para administrar festivales.");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(cuerpo, headers);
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
     * Página de resultados devuelta por el servicio de festivales.
     *
     * @param data eventos de la página.
     * @param paginacion metadatos de paginación.
     */
    public record PaginaEventos(List<Evento> data, Paginacion paginacion) {
    }

    /**
     * Metadatos de paginación de los resultados de festivales.
     *
     * @param page número de página solicitada
     * @param limit cantidad máxima de resultados por página
     * @param total total de resultados.
     * @param totalPages valor de totalPages asociado al tipo Paginacion.
     */
    public record Paginacion(Integer page, Integer limit, Integer total, Integer totalPages) {
    }

    /**
     * Datos de un evento publicado por el servicio de festivales.
     *
     * @param id identificador de evento.
     * @param nombre nombre.
     * @param descripcion descripción.
     * @param fechaInicio fecha de inicio.
     * @param fechaFin fecha y hora de finalización del evento
     * @param ubicacion valor de ubicacion asociado al tipo Evento.
     * @param imagenUrl URL de la imagen.
     * @param estado estado.
     * @param aforo valor de aforo asociado al tipo Evento.
     */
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

    /**
     * Ubicación de un festival.
     *
     * @param nombre nombre.
     * @param direccion dirección.
     * @param ciudad ciudad.
     * @param pais país donde se celebra el festival
     * @param latitud valor de latitud asociado al tipo Ubicacion.
     * @param longitud valor de longitud asociado al tipo Ubicacion.
     */
    public record Ubicacion(
            String nombre,
            String direccion,
            String ciudad,
            String pais,
            Double latitud,
            Double longitud) {
    }

    /**
     * Datos necesarios para crear un evento.
     *
     * @param nombre nombre.
     * @param descripcion descripción.
     * @param fechaInicio fecha de inicio.
     * @param fechaFin fecha y hora de finalización del evento
     * @param ubicacion valor de ubicacion asociado al tipo EventoCreacion.
     * @param imagenUrl URL de la imagen.
     * @param estado estado.
     * @param aforo valor de aforo asociado al tipo EventoCreacion.
     */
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
