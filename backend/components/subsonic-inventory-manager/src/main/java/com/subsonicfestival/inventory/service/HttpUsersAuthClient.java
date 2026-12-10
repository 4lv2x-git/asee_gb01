package com.subsonicfestival.inventory.service;

import java.net.URI;

import com.subsonicfestival.inventory.exception.ServicioNoDisponibleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Cliente HTTP para consultar roles en el servicio de usuarios.
 */
@Component
public class HttpUsersAuthClient implements UsersAuthClient {

    private static final Logger log = LoggerFactory.getLogger(HttpUsersAuthClient.class);
    private static final String INTERNAL_KEY_HEADER = "X-Internal-Key";

    private final RestTemplate restTemplate;
    private final String usersAuthServiceUrl;
    private final String internalApiKey;

    /**
     * Crea el cliente con la configuración de Spring y las variables del entorno.
     *
     * @param builder constructor del cliente HTTP.
     * @param usersAuthServiceUrl URL base del servicio de usuarios.
     * @param internalApiKey clave compartida para las llamadas entre servicios.
     */
    @Autowired
    public HttpUsersAuthClient(
            RestTemplateBuilder builder,
            @Value("${users-auth.url:http://localhost:8000}") String usersAuthServiceUrl,
            @Value("${users-auth.internal-api-key}") String internalApiKey) {
        this(builder.build(), usersAuthServiceUrl, internalApiKey);
    }

    HttpUsersAuthClient(
            RestTemplate restTemplate,
            String usersAuthServiceUrl,
            String internalApiKey) {
        if (internalApiKey == null || internalApiKey.isBlank()) {
            throw new IllegalArgumentException("La clave interna del servicio de usuarios es obligatoria");
        }
        this.restTemplate = restTemplate;
        this.usersAuthServiceUrl = usersAuthServiceUrl.endsWith("/")
                ? usersAuthServiceUrl.substring(0, usersAuthServiceUrl.length() - 1)
                : usersAuthServiceUrl;
        this.internalApiKey = internalApiKey;
    }

    /**
     * Consulta al servicio de usuarios si una cuenta activa tiene rol de cliente.
     *
     * @param userId identificador de usuario consultado.
     * @return {@code true} si el servicio de usuarios confirma el rol de cliente.
     * @throws ServicioNoDisponibleException si el servicio no responde o devuelve datos inválidos.
     */
    @Override
    public boolean esCliente(String userId) {
        URI uri = UriComponentsBuilder.fromUriString(usersAuthServiceUrl)
                .pathSegment("v1", "usuarios", "{userId}", "verificar-rol")
                .queryParam("rolEsperado", "cliente")
                .encode()
                .buildAndExpand(userId)
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.set(INTERNAL_KEY_HEADER, internalApiKey);

        try {
            ResponseEntity<RolVerificacionResponse> response = restTemplate.exchange(
                    uri,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    RolVerificacionResponse.class);
            RolVerificacionResponse resultado = response.getBody();
            if (resultado == null
                    || !userId.equals(resultado.id())
                    || resultado.rolValido() == null) {
                throw new ServicioNoDisponibleException(
                        "El servicio de usuarios devolvió una respuesta inválida al comprobar el rol");
            }
            return resultado.rolValido();
        } catch (RestClientException exception) {
            log.error("No se pudo consultar el rol del usuario en el servicio de usuarios", exception);
            throw new ServicioNoDisponibleException(
                    "No se pudo contactar con el servicio de usuarios para comprobar el rol");
        }
    }

    private record RolVerificacionResponse(String id, Boolean rolValido) {
    }
}
