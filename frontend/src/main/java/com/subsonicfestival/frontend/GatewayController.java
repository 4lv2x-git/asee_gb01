package com.subsonicfestival.frontend;

import com.subsonicfestival.frontend.web.Sesion;
import com.subsonicfestival.frontend.web.dto.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Expone rutas de gateway y reenvía solicitudes entre el navegador y los microservicios.
 */
@RestController
@RequestMapping("/api/gateway")
public class GatewayController {

    private static final Set<String> HOP_BY_HOP_HEADERS = Set.of(
            "connection",
            "keep-alive",
            "proxy-authenticate",
            "proxy-authorization",
            "te",
            "trailer",
            "transfer-encoding",
            "upgrade");

    private final RestTemplate restTemplate;
    private final String eventsUrl;
    private final String artistsUrl;
    private final String authUrl;
    private final String inventoryUrl;
    private final String groundsUrl;
    private final Sesion sesion;

    /**
     * Crea una instancia de {@code GatewayController} con los valores especificados.
     *
     * @param restTemplate cliente HTTP de Spring para comunicarse con los microservicios.
     * @param sesion sesión asociada al usuario.
     * @param eventsUrl URL base del microservicio de festivales y pases.
     * @param artistsUrl URL base del microservicio de artistas y blog.
     * @param authUrl URL base del microservicio de usuarios y autenticación.
     * @param inventoryUrl URL base del microservicio de inventario.
     * @param groundsUrl URL base del microservicio de recintos.
     */
    public GatewayController(RestTemplate restTemplate,
                             Sesion sesion,
                             @Value("${gateway.events-url}") String eventsUrl,
                             @Value("${gateway.artists-url}") String artistsUrl,
                             @Value("${gateway.auth-url}") String authUrl,
                             @Value("${gateway.inventory-url}") String inventoryUrl,
                             @Value("${gateway.grounds-url}") String groundsUrl) {
        this.restTemplate = restTemplate;
        this.sesion = sesion;
        this.eventsUrl = eventsUrl;
        this.artistsUrl = artistsUrl;
        this.authUrl = authUrl;
        this.inventoryUrl = inventoryUrl;
        this.groundsUrl = groundsUrl;
    }

    /**
     * Reenvía la consulta al microservicio configurado para esta ruta.
     *
     * @param parameters parámetros de consulta que se añaden a la petición reenviada.
     *
     * @return Respuesta del servicio de festivales con el listado de eventos y el estado HTTP remoto.
     */
    @GetMapping("/events")
    public ResponseEntity<?> events(@RequestParam Map<String, String> parameters) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(eventsUrl + "/eventos");
        parameters.forEach(builder::queryParam);
        return proxy(builder.build().encode().toUriString(), HttpMethod.GET, null, null);
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     *
     * @return Respuesta del servicio de festivales con los datos del evento solicitado.
     */
    @GetMapping("/events/{id}")
    public ResponseEntity<?> event(@PathVariable("id") String id) {
        return proxy(eventsUrl + "/eventos/" + id, HttpMethod.GET, null, null);
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     *
     * @return Respuesta del servicio de festivales con los pases del evento.
     */
    @GetMapping("/events/{id}/passes")
    public ResponseEntity<?> passes(@PathVariable("id") String id) {
        return proxy(eventsUrl + "/eventos/" + id + "/pases", HttpMethod.GET, null, null);
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     *
     * @return Respuesta del servicio de festivales con la escaleta del evento.
     */
    @GetMapping("/events/{id}/schedule")
    public ResponseEntity<?> schedule(@PathVariable("id") String id) {
        return proxy(eventsUrl + "/eventos/" + id + "/escaleta", HttpMethod.GET, null, null);
    }

    /**
     * Reenvía la consulta al microservicio configurado para esta ruta.
     *
     * @return Respuesta del servicio de artistas con el listado disponible.
     */
    @GetMapping("/artists")
    public ResponseEntity<?> artists() {
        return proxy(artistsUrl + "/v1/artistas", HttpMethod.GET, null, null);
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     *
     * @return Respuesta del servicio de artistas con la ficha solicitada.
     */
    @GetMapping("/artists/{id}")
    public ResponseEntity<?> artist(@PathVariable("id") String id) {
        return proxy(artistsUrl + "/v1/artistas/" + id, HttpMethod.GET, null, null);
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     *
     * @return Respuesta del servicio de autenticaci?n con el resultado del inicio de sesi?n.
     */
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Object body) {
        return proxy(authUrl + "/v1/auth/login", HttpMethod.POST, body, null);
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     *
     * @return Respuesta del servicio de autenticaci?n con el resultado del registro.
     */
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody Object body) {
        return proxy(authUrl + "/v1/auth/register", HttpMethod.POST, body, null);
    }

    /**
     * Reenvía la consulta al microservicio configurado para esta ruta.
     *
     * @param parameters parámetros de consulta que se añaden a la petición reenviada.
     *
     * @return Respuesta del servicio de inventario con el listado filtrado de productos.
     */
    @GetMapping("/products")
    public ResponseEntity<?> products(@RequestParam Map<String, String> parameters) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(inventoryUrl + "/inventario/productos");
        parameters.forEach(builder::queryParam);
        return proxy(builder.build().encode().toUriString(), HttpMethod.GET, null, null);
    }

    /**
     * Valida la sesión y el rol de proveedor antes de consultar sus productos.
     *
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Listado de productos del proveedor o respuesta de error de autenticaci?n/autorizaci?n.
     */
    @GetMapping("/products/mine")
    public ResponseEntity<?> ownProducts(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            HttpServletRequest request) {
        Usuario usuario = usuarioAutenticado(request, authorization);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "AUTH_REQUIRED", "message", "Inicia sesión como proveedor."));
        }
        if (!usuario.esProveedor()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "ROLE_REQUIRED", "message", "Esta opción es solo para proveedores."));
        }
        return proxy(inventoryUrl + "/inventario/productos/mios", HttpMethod.GET, null,
                authorization(authorization, request), usuario.id(), usuario.rol());
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     *
     * @return Respuesta del servicio de inventario con el producto solicitado.
     */
    @GetMapping("/products/{id}")
    public ResponseEntity<?> product(@PathVariable("id") String id) {
        return proxy(inventoryUrl + "/inventario/productos/" + id, HttpMethod.GET, null, null);
    }

    /**
     * Reenvía la consulta al microservicio configurado para esta ruta.
     *
     * @param parameters parámetros de consulta que se añaden a la petición reenviada.
     *
     * @return Respuesta del servicio de recintos con el listado que corresponde a los filtros.
     */
    @GetMapping("/grounds")
    public ResponseEntity<?> grounds(@RequestParam Map<String, String> parameters) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(groundsUrl + "/api/grounds");
        parameters.forEach(builder::queryParam);
        return proxy(builder.build().encode().toUriString(), HttpMethod.GET, null, null);
    }

    /**
     * Envía al servicio de recintos la solicitud para crear un espacio.
     *
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de recintos con el espacio creado o el error de la solicitud.
     */
    @PostMapping("/grounds")
    public ResponseEntity<?> createGround(@RequestBody Object body,
                                          @RequestHeader(value = "Authorization", required = false) String authorization,
                                          HttpServletRequest request) {
        return proxyGround(groundsUrl + "/api/grounds", HttpMethod.POST, body, authorization, request);
    }

    /**
     * Envía al servicio de recintos los cambios del espacio indicado.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de recintos con el espacio actualizado o el error de la solicitud.
     */
    @PutMapping("/grounds/{id}")
    public ResponseEntity<?> updateGround(@PathVariable("id") String id,
                                          @RequestBody Object body,
                                          @RequestHeader(value = "Authorization", required = false) String authorization,
                                          HttpServletRequest request) {
        return proxyGround(groundsUrl + "/api/grounds/" + id, HttpMethod.PUT, body, authorization, request);
    }

    /**
     * Solicita al servicio de recintos eliminar el espacio indicado.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de recintos que confirma la eliminaci?n o comunica el error.
     */
    @DeleteMapping("/grounds/{id}")
    public ResponseEntity<?> deleteGround(@PathVariable("id") String id,
                                          @RequestHeader(value = "Authorization", required = false) String authorization,
                                          HttpServletRequest request) {
        return proxyGround(groundsUrl + "/api/grounds/" + id, HttpMethod.DELETE, null, authorization, request);
    }

    /**
     * Valida y transmite la solicitud de alquiler del espacio al servicio de recintos.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de recintos con el resultado de la solicitud de alquiler.
     */
    @PostMapping("/grounds/{id}/rent")
    public ResponseEntity<?> rentGround(@PathVariable("id") String id,
                                        @RequestBody Object body,
                                        @RequestHeader(value = "Authorization", required = false) String authorization,
                                        HttpServletRequest request) {
        Usuario usuario = usuarioAutenticado(request, authorization);
        Object solicitud = body;
        if (usuario != null && body instanceof Map<?, ?> datos) {
            Map<String, Object> datosVerificados = new LinkedHashMap<>();
            datos.forEach((key, value) -> {
                if (key instanceof String nombre) {
                    datosVerificados.put(nombre, value);
                }
            });
            datosVerificados.put("proveedor_id", usuario.id());
            solicitud = datosVerificados;
        }
        return proxy(groundsUrl + "/api/grounds/" + id + "/alquilar", HttpMethod.POST, solicitud,
                authorization(authorization, request),
                usuario == null ? null : usuario.id(),
                usuario == null ? null : usuario.rol());
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de inventario con los pedidos asociados al usuario.
     */
    @GetMapping("/orders")
    public ResponseEntity<?> orders(@RequestHeader(value = "Authorization", required = false) String authorization,
                                    HttpServletRequest request) {
        return proxy(inventoryUrl + "/pedidos", HttpMethod.GET, null,
                authorization(authorization, request), userId(request, authorization));
    }

    /**
     * Crea la operación de orden.
     *
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de inventario con el pedido creado o el error correspondiente.
     */
    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody Object body,
                                         @RequestHeader(value = "Authorization", required = false) String authorization,
                                         HttpServletRequest request) {
        return proxy(inventoryUrl + "/pedidos", HttpMethod.POST, body,
                authorization(authorization, request), userId(request, authorization));
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de inventario con el pedido solicitado.
     */
    @GetMapping("/orders/{id}")
    public ResponseEntity<?> order(@PathVariable("id") String id,
                                   @RequestHeader(value = "Authorization", required = false) String authorization,
                                   HttpServletRequest request) {
        return proxy(inventoryUrl + "/pedidos/" + id, HttpMethod.GET, null,
                authorization(authorization, request), userId(request, authorization));
    }

    /**
     * Solicita al servicio de inventario cancelar el pedido indicado.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de inventario con el resultado de la cancelaci?n del pedido.
     */
    @PostMapping("/orders/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable("id") String id,
                                         @RequestHeader(value = "Authorization", required = false) String authorization,
                                         HttpServletRequest request) {
        return proxy(inventoryUrl + "/pedidos/" + id + "/cancelacion", HttpMethod.POST, null,
                authorization(authorization, request), userId(request, authorization));
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de inventario con la entrada solicitada.
     */
    @GetMapping("/entries/{id}")
    public ResponseEntity<?> entry(@PathVariable("id") String id,
                                   @RequestHeader(value = "Authorization", required = false) String authorization,
                                   HttpServletRequest request) {
        return proxy(inventoryUrl + "/entradas/" + id, HttpMethod.GET, null,
                authorization(authorization, request), userId(request, authorization));
    }

    /**
     * Solicita al servicio de inventario cancelar la entrada indicada.
     *
     * @param id identificador de evento, producto, espacio, pedido o entrada indicado en la ruta.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de inventario con el resultado de la cancelaci?n de la entrada.
     */
    @PostMapping("/entries/{id}/cancel")
    public ResponseEntity<?> cancelEntry(@PathVariable("id") String id,
                                         @RequestHeader(value = "Authorization", required = false) String authorization,
                                         HttpServletRequest request) {
        return proxy(inventoryUrl + "/entradas/" + id + "/cancelacion", HttpMethod.POST, null,
                authorization(authorization, request), userId(request, authorization));
    }

    /**
     * Reenvía la solicitud al servicio de recintos.
     *
     * @param url URL completa del endpoint remoto al que se enviará la solicitud.
     * @param method verbo HTTP que se ejecutará en el servicio remoto.
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     * @param requestAuthorization Encabezado Authorization recibido en la solicitud HTTP.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return Respuesta del servicio de recintos o respuesta de error controlada si la comunicaci?n falla.
     */
    private ResponseEntity<?> proxyGround(
            String url,
            HttpMethod method,
            Object body,
            String requestAuthorization,
            HttpServletRequest request) {
        Usuario usuario = usuarioAutenticado(request, requestAuthorization);
        return proxy(url, method, body, authorization(requestAuthorization, request),
                usuario == null ? null : usuario.id(),
                usuario == null ? null : usuario.rol());
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param url URL completa del endpoint remoto al que se enviará la solicitud.
     * @param method verbo HTTP que se ejecutará en el servicio remoto.
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     *
     * @return Respuesta del servicio de destino o respuesta de error controlada si la comunicaci?n falla.
     */
    private ResponseEntity<?> proxy(String url, HttpMethod method, Object body, String authorization) {
        return proxy(url, method, body, authorization, null);
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param url URL completa del endpoint remoto al que se enviará la solicitud.
     * @param method verbo HTTP que se ejecutará en el servicio remoto.
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param userId identificador autenticado que se propaga en el encabezado interno.
     *
     * @return Respuesta del servicio de destino o respuesta de error controlada si la comunicaci?n falla.
     */
    private ResponseEntity<?> proxy(String url, HttpMethod method, Object body, String authorization, String userId) {
        return proxy(url, method, body, authorization, userId, null);
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param url URL completa del endpoint remoto al que se enviará la solicitud.
     * @param method verbo HTTP que se ejecutará en el servicio remoto.
     * @param body cuerpo JSON que se transmitirá al endpoint de destino.
     * @param authorization encabezado Bearer opcional que se reenvía al servicio de destino.
     * @param userId identificador autenticado que se propaga en el encabezado interno.
     * @param role rol autenticado que se propaga en el encabezado interno.
     *
     * @return Respuesta del servicio de destino o respuesta de error controlada si la comunicaci?n falla.
     */
    private ResponseEntity<?> proxy(String url, HttpMethod method, Object body, String authorization, String userId, String role) {
        try {
            HttpHeaders headers = new HttpHeaders();
            if (authorization != null) {
                headers.set("Authorization", authorization);
            }
            if (userId != null && !userId.isBlank()) {
                headers.set("X-User-Id", userId.trim());
            }
            if (role != null && !role.isBlank()) {
                headers.set("X-User-Role", role.trim());
            }
            HttpEntity<?> entity = body == null ? new HttpEntity<>(headers) : new HttpEntity<>(body, headers);
            ResponseEntity<Object> upstream = restTemplate.exchange(url, method, entity, Object.class);
            return new ResponseEntity<>(
                    upstream.getBody(),
                    responseHeaders(upstream.getHeaders()),
                    upstream.getStatusCode());
        } catch (HttpStatusCodeException exception) {
            String responseBody = exception.getResponseBodyAsString();
            if (responseBody == null || responseBody.isBlank()) {
                return ResponseEntity.status(exception.getStatusCode()).body(Map.of(
                        "error", "UPSTREAM_ERROR",
                        "message", "El microservicio respondio con un error",
                        "url", url
                ));
            }
            return ResponseEntity.status(exception.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(responseBody);
        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "error", "SERVICE_UNAVAILABLE",
                    "message", "El microservicio no esta disponible",
                    "url", url
            ));
        }
    }

    private static HttpHeaders responseHeaders(HttpHeaders upstreamHeaders) {
        Set<String> excludedHeaders = new HashSet<>(HOP_BY_HOP_HEADERS);
        for (String connectionHeader : upstreamHeaders.getOrEmpty(HttpHeaders.CONNECTION)) {
            Arrays.stream(connectionHeader.split(","))
                    .map(String::trim)
                    .filter(header -> !header.isEmpty())
                    .map(header -> header.toLowerCase(Locale.ROOT))
                    .forEach(excludedHeaders::add);
        }

        HttpHeaders headers = new HttpHeaders();
        upstreamHeaders.forEach((name, values) -> {
            String normalizedName = name.toLowerCase(Locale.ROOT);
            if (!excludedHeaders.contains(normalizedName)
                    && !HttpHeaders.CONTENT_LENGTH.equalsIgnoreCase(name)
                    && !HttpHeaders.CONTENT_ENCODING.equalsIgnoreCase(name)) {
                headers.put(name, values);
            }
        });
        return headers;
    }

    /**
     * Reenvía la solicitud al endpoint correspondiente del microservicio.
     *
     * @param requestHeader Encabezado de la solicitud HTTP que se desea inspeccionar.
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    private String authorization(String requestHeader, HttpServletRequest request) {
        if (sesion.activa(request.getSession(false))) {
            String token = sesion.token(request.getSession(false));
            return token == null ? null : "Bearer " + token;
        }
        if (requestHeader != null && !requestHeader.isBlank()) {
            return requestHeader;
        }
        return null;
    }

    /**
     * Gestiona la operación de identificador.
     *
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     * @param requestAuthorization Encabezado Authorization recibido en la solicitud HTTP.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    private String userId(HttpServletRequest request, String requestAuthorization) {
        Usuario usuario = usuarioAutenticado(request, requestAuthorization);
        return usuario == null ? null : usuario.id();
    }

    /**
     * Gestiona la operación de autenticado.
     *
     * @param request solicitud actual, usada para recuperar la identidad de la sesión.
     * @param requestAuthorization Encabezado Authorization recibido en la solicitud HTTP.
     *
     * @return resultado de la operación de el reenvío de solicitudes a los servicios.
     *
     * @throws ResponseStatusException si la solicitud debe responderse con un estado HTTP de error.
     */
    private Usuario usuarioAutenticado(HttpServletRequest request, String requestAuthorization) {
        var sesionHttp = request.getSession(false);
        if (sesion.activa(sesionHttp)) {
            return sesion.usuario(sesionHttp);
        }
        String bearer = authorization(requestAuthorization, request);
        if (bearer == null || !bearer.startsWith("Bearer ") || bearer.length() <= 7) {
            return null;
        }
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, bearer);
        try {
            return restTemplate.exchange(authUrl + "/v1/usuarios/perfil",
                    HttpMethod.GET, new HttpEntity<>(headers), Usuario.class).getBody();
        } catch (HttpStatusCodeException exception) {
            if (exception.getStatusCode() == HttpStatus.UNAUTHORIZED
                    || exception.getStatusCode() == HttpStatus.FORBIDDEN) {
                return null;
            }
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo validar la sesión en el servicio de usuarios",
                    exception);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo contactar con el servicio de usuarios",
                    exception);
        }
    }
}
