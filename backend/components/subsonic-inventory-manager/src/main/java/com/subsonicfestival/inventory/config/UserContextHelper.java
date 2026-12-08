package com.subsonicfestival.inventory.config;

import com.subsonicfestival.inventory.exception.UnauthorizedException;
import com.subsonicfestival.inventory.exception.ForbiddenException;
import com.subsonicfestival.inventory.exception.ServicioNoDisponibleException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;

@Component
public class UserContextHelper {

    private final RestTemplate restTemplate;
    private final String authServiceUrl;

    public UserContextHelper(
            RestTemplateBuilder builder,
            @Value("${users-auth.url:http://localhost:8000}") String authServiceUrl) {
        this.restTemplate = builder.build();
        this.authServiceUrl = authServiceUrl.endsWith("/")
                ? authServiceUrl.substring(0, authServiceUrl.length() - 1)
                : authServiceUrl;
    }

    public UsuarioAutenticado obtenerContextoAutenticado(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ") || authHeader.length() <= 7) {
            throw new UnauthorizedException("Token no recibido o inválido");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authHeader);
        try {
            ResponseEntity<UsuarioAutenticado> response = restTemplate.exchange(
                    authServiceUrl + "/v1/usuarios/perfil",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    UsuarioAutenticado.class);
            UsuarioAutenticado usuario = response.getBody();
            if (usuario == null || usuario.id() == null || usuario.rol() == null) {
                throw new UnauthorizedException("El servicio de usuarios devolvió una sesión incompleta");
            }
            return usuario;
        } catch (HttpStatusCodeException exception) {
            if (exception.getStatusCode().value() == 401) {
                throw new UnauthorizedException("Token inválido o caducado");
            }
            if (exception.getStatusCode().value() == 403) {
                throw new ForbiddenException("La cuenta está suspendida o no tiene acceso");
            }
            throw new ServicioNoDisponibleException(
                    "No se pudo validar la sesión en el servicio de usuarios");
        } catch (RestClientException exception) {
            throw new ServicioNoDisponibleException(
                    "No se pudo contactar con el servicio de usuarios para validar la sesión");
        }
    }

    public String obtenerUsuarioAutenticado(HttpServletRequest request) {
        return obtenerContextoAutenticado(request).id();
    }

    public String obtenerUsuarioOpcional(HttpServletRequest request, String fallbackDefault) {
        try {
            return obtenerUsuarioAutenticado(request);
        } catch (UnauthorizedException e) {
            return fallbackDefault != null ? fallbackDefault : "usr-cliente-001";
        }
    }

    public record UsuarioAutenticado(String id, String rol, String empresa) {

        public boolean esProveedor() {
            return "proveedor".equals(rol);
        }

        public boolean esGestor() {
            return "admin".equals(rol) || "gestor".equals(rol);
        }
    }
}
