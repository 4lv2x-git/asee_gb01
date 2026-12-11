package com.subsonicfestival.frontend.web;

import com.subsonicfestival.frontend.web.dto.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Estado de sesion para la portada estatica.
 *
 * <p>La portada ({@code index.html}) se sirve como recurso estatico, asi que no
 * puede resolver la sesion con Thymeleaf. Este endpoint devuelve solo los datos
 * publicos necesarios para mostrar el acceso al perfil en su cabecera. El token
 * nunca se expone.</p>
 */
@RestController
public class SesionApiController {

    private final Sesion sesion;
    private final Textos textos;

    /**
     * Crea una instancia de {@code SesionApiController} con los valores especificados.
     *
     * @param sesion sesión asociada al usuario.
     * @param textos Servicio de normalizaci?n y presentaci?n de textos.
     */
    public SesionApiController(Sesion sesion, Textos textos) {
        this.sesion = sesion;
        this.textos = textos;
    }

    /**
     * Indica si se cumple la condición de estado.
     *
     * @param request solicitud HTTP asociada a la operación.
     *
     * @return Respuesta HTTP con el estado de autenticaci?n y el perfil visible para esta sesi?n.
     */
    @GetMapping("/api/sesion")
    public ResponseEntity<EstadoSesion> estado(HttpServletRequest request) {
        HttpSession sesionHttp = request.getSession(false);
        CacheControl sinCache = CacheControl.noStore();

        if (!sesion.activa(sesionHttp)) {
            return ResponseEntity.ok()
                    .cacheControl(sinCache)
                    .body(new EstadoSesion(false, null, null, null, null));
        }

        Usuario usuario = sesion.usuario(sesionHttp);
        return ResponseEntity.ok()
                .cacheControl(sinCache)
                .body(new EstadoSesion(
                        true,
                        usuario == null ? null : usuario.id(),
                        usuario == null ? null : usuario.nombre(),
                        usuario == null ? null : textos.iniciales(usuario.nombre()),
                        usuario == null ? null : usuario.rol()));
    }

    /**
     * Datos públicos de la sesión necesarios para mostrar el estado de autenticación.
     *
     * @param autenticado indica si existe una sesión autenticada
     * @param id identificador del usuario autenticado
     * @param nombre nombre del usuario autenticado
     * @param iniciales iniciales del usuario para mostrar en la interfaz
     * @param rol rol del usuario autenticado
     */
    public record EstadoSesion(boolean autenticado, String id, String nombre, String iniciales, String rol) {
    }
}
