package com.subsonicfestival.inventory.service;

import java.net.http.HttpClient;
import java.time.Duration;

import com.subsonicfestival.inventory.exception.InsufficientStockException;
import com.subsonicfestival.inventory.exception.ResourceNotFoundException;
import com.subsonicfestival.inventory.exception.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cliente para comunicarse con HttpFestivalPase.
 */
@Component
public class HttpFestivalPaseClient implements FestivalPaseClient {

    private static final Logger log = LoggerFactory.getLogger(HttpFestivalPaseClient.class);

    private final RestTemplate restTemplate;
    private final String festivalsServiceUrl;

    /**
     * Crea una instancia de {@code HttpFestivalPaseClient} con los valores especificados.
     *
     * @param builder Generador que acumula los par?metros de consulta antes de construir la URI.
     * @param festivalsServiceUrl URL base del microservicio de festivales.
     */
    @Autowired
    public HttpFestivalPaseClient(
            RestTemplateBuilder builder,
            @Value("${FESTIVALS_SERVICE_URL:http://localhost:8001}") String festivalsServiceUrl) {
        this(createRestTemplate(builder), festivalsServiceUrl);
    }

    HttpFestivalPaseClient(RestTemplate restTemplate, String festivalsServiceUrl) {
        this.restTemplate = restTemplate;
        this.festivalsServiceUrl = festivalsServiceUrl.endsWith("/")
                ? festivalsServiceUrl.substring(0, festivalsServiceUrl.length() - 1)
                : festivalsServiceUrl;
    }

    /**
     * Crea la operación de REST plantilla.
     *
     * @param builder Generador que acumula los par?metros de consulta antes de construir la URI.
     *
     * @return resultado de la operación de http festival pase.
     */
    private static RestTemplate createRestTemplate(RestTemplateBuilder builder) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        return builder.requestFactory(() -> requestFactory).build();
    }

    /**
     * Obtiene los datos del pase disponible para el evento indicado.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
     *
     * @return resultado de la operación de http festival pase.
     *
     * @throws InsufficientStockException si no hay stock suficiente para completar la operación.
     * @throws ResourceNotFoundException si no se encuentra el recurso solicitado.
     * @throws ServicioNoDisponibleException si el servicio externo no está disponible.
     */
    @Override
    public Pase obtenerPaseDisponible(String eventoId, String paseId, int cantidad) {
        String path = festivalsServiceUrl + "/eventos/{eventoId}/pases/{paseId}";
        String availabilityPath = path + "/disponibilidad?cantidad={cantidad}";

        try {
            Disponibilidad disponibilidad = restTemplate.getForObject(
                    availabilityPath,
                    Disponibilidad.class,
                    eventoId,
                    paseId,
                    cantidad);
            if (disponibilidad == null || !disponibilidad.existeEvento() || !disponibilidad.existePase()) {
                throw new ResourceNotFoundException(
                        "EVENTO_PASE_NO_ENCONTRADO",
                        "El evento o el pase no existe");
            }
            if (!disponibilidad.disponible()) {
                throw new InsufficientStockException("No hay stock suficiente para el pase solicitado");
            }

            return consultarPase(path, eventoId, paseId);
        } catch (HttpStatusCodeException exception) {
            throw mapUpstreamException(exception);
        } catch (RestClientException exception) {
            log.error("No se pudo consultar el pase en el servicio de festivales", exception);
            throw new ServicioNoDisponibleException(
                    "No se pudo contactar con el servicio de festivales para consultar el pase");
        }
    }

    /**
     * Obtiene del servicio de festivales un pase perteneciente al evento indicado.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @return datos actuales del pase.
     * @throws ResourceNotFoundException si el evento o el pase no existe.
     * @throws ServicioNoDisponibleException si el servicio remoto no responde correctamente.
     */
    @Override
    public Pase obtenerPase(String eventoId, String paseId) {
        String path = festivalsServiceUrl + "/eventos/{eventoId}/pases/{paseId}";
        try {
            return consultarPase(path, eventoId, paseId);
        } catch (HttpStatusCodeException exception) {
            throw mapUpstreamException(exception);
        } catch (RestClientException exception) {
            log.error("No se pudo consultar el pase en el servicio de festivales", exception);
            throw new ServicioNoDisponibleException(
                    "No se pudo contactar con el servicio de festivales para consultar el pase");
        }
    }

    private Pase consultarPase(String path, String eventoId, String paseId) {
        Pase pase = restTemplate.getForObject(path, Pase.class, eventoId, paseId);
        if (pase == null
                || !eventoId.equals(pase.eventoId())
                || !paseId.equals(pase.id())
                || pase.nombre() == null
                || pase.nombre().isBlank()
                || pase.precio() == null
                || pase.precio() < 0) {
            throw new ServicioNoDisponibleException(
                    "El servicio de festivales devolvió datos incompletos para el pase");
        }
        return pase;
    }

    /**
     * Ajusta la operación de stock.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @param operacion Tipo de ajuste de stock que debe aplicar el servicio de festivales.
     * @param cantidad N?mero de unidades solicitadas o afectadas por la operaci?n.
     *
     * @throws ServicioNoDisponibleException si el servicio externo no está disponible.
     */
    @Override
    public void ajustarStock(String eventoId, String paseId, String operacion, int cantidad) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AjusteStock> request = new HttpEntity<>(new AjusteStock(operacion, cantidad), headers);
        String path = festivalsServiceUrl + "/eventos/{eventoId}/pases/{paseId}/stock";

        try {
            restTemplate.exchange(path, HttpMethod.PATCH, request, Object.class, eventoId, paseId);
        } catch (HttpStatusCodeException exception) {
            throw mapUpstreamException(exception);
        } catch (RestClientException exception) {
            log.error("No se pudo actualizar el stock del pase en el servicio de festivales", exception);
            throw new ServicioNoDisponibleException(
                    "No se pudo contactar con el servicio de festivales para actualizar el stock del pase");
        }
    }

    /**
     * Gestiona la operación de servicio externo excepción.
     *
     * @param exception Excepci?n cuya informaci?n se transforma o propaga.
     *
     * @return resultado de la operación de http festival pase.
     */
    private RuntimeException mapUpstreamException(HttpStatusCodeException exception) {
        int status = exception.getStatusCode().value();
        if (status == 404 || status == 422) {
            return new ResourceNotFoundException(
                    "EVENTO_PASE_NO_ENCONTRADO",
                    "El evento o el pase no existe");
        }
        if (status == 409) {
            return new InsufficientStockException("No hay stock suficiente para el pase solicitado");
        }
        return new ServicioNoDisponibleException(
                "El servicio de festivales no pudo completar la operación del pase");
    }

    /**
     * Resultado de consultar la disponibilidad de un evento, pase y stock.
     *
     * @param existeEvento valor de existeEvento asociado al tipo Disponibilidad.
     * @param existePase valor de existePase asociado al tipo Disponibilidad.
     * @param disponible valor de disponible asociado al tipo Disponibilidad.
     */
    private record Disponibilidad(
            boolean existeEvento,
            boolean existePase,
            boolean disponible) {
    }

    /**
     * Solicitud para ajustar el stock de pases de un evento.
     *
     * @param operacion operación de ajuste.
     * @param cantidad cantidad.
     */
    private record AjusteStock(String operacion, int cantidad) {
    }
}
