package com.subsonicfestival.frontend.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.subsonicfestival.frontend.web.dto.TokenResponse;
import com.subsonicfestival.frontend.web.dto.Usuario;
import java.net.http.HttpClient;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Cliente Java del microservicio {@code subsonic-users-auth}.
 *
 * <p>Todas las llamadas se hacen desde el servidor; el navegador nunca habla
 * directamente con la API de usuarios.</p>
 */
@Service
public class UsuariosAuthClient {

    private static final String SERVICIO_NO_DISPONIBLE =
            "No se pudo contactar con el servicio de usuarios. Comprueba que subsonic-users-auth está en marcha.";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    /**
     * Crea una instancia de {@code UsuariosAuthClient} con los valores especificados.
     *
     * @param baseUrl URL base del servicio remoto.
     * @param objectMapper Conversor Jackson usado para serializar o deserializar JSON.
     */
    public UsuariosAuthClient(
            @Value("${subsonic.users-auth.url:http://localhost:8000}") String baseUrl,
            ObjectMapper objectMapper) {
        // Se fuerza HTTP/1.1: el intento de upgrade h2c de java.net.http envía el
        // cuerpo en chunked y uvicorn (FastAPI) lo rechaza con un 422.
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();
        this.restClient = RestClient.builder()
                .baseUrl(sinBarraFinal(baseUrl))
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .build();
        this.objectMapper = objectMapper;
    }

    /**
     * Ejecuta la operación de usuarios auth solicitada.
     *
     * @param correo Direcci?n de correo electr?nico asociada a la cuenta.
     * @param password Contrase?a actual o nueva que se valida en la solicitud.
     *
     * @return resultado de la operación de usuarios auth.
     */
    public TokenResponse login(String correo, String password) {
        return ejecutar(() -> restClient.post()
                .uri("/v1/auth/login")
                .body(Map.of("correo", correo, "password", password))
                .retrieve()
                .body(TokenResponse.class));
    }

    /**
     * Ejecuta la operación de usuarios auth solicitada.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     */
    public void logout(String token) {
        ejecutar(() -> {
            restClient.post()
                    .uri("/v1/auth/logout")
                    .header(HttpHeaders.AUTHORIZATION, portador(token))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        });
    }

    /**
     * Ejecuta la operación de usuarios auth solicitada.
     *
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     * @param correo Direcci?n de correo electr?nico asociada a la cuenta.
     * @param password Contrase?a actual o nueva que se valida en la solicitud.
     * @param rol Rol de acceso que se verifica o asigna al usuario.
     * @param empresa Nombre de la empresa del proveedor.
     * @param tipoServicio Categor?a del servicio que ofrece el proveedor.
     * @param descripcionServicio Descripci?n del servicio que ofrece el proveedor.
     *
     * @return resultado de la operación de usuarios auth.
     */
    public Usuario registrar(
            String nombre,
            String correo,
            String password,
            String rol,
            String empresa,
            String tipoServicio,
            String descripcionServicio) {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("nombre", nombre);
        cuerpo.put("correo", correo);
        cuerpo.put("password", password);
        cuerpo.put("rol", rol);
        cuerpo.put("empresa", empresa);
        cuerpo.put("tipoServicio", tipoServicio);
        cuerpo.put("descripcionServicio", descripcionServicio);
        return ejecutar(() -> restClient.post()
                .uri("/v1/auth/register")
                .body(cuerpo)
                .retrieve()
                .body(Usuario.class));
    }

    /**
     * Recupera la operación de contraseña.
     *
     * @param correo Direcci?n de correo electr?nico asociada a la cuenta.
     */
    public void recuperarPassword(String correo) {
        ejecutar(() -> {
            restClient.post()
                    .uri("/v1/auth/forgot-password")
                    .body(Map.of("correo", correo))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        });
    }

    /**
     * Restablece la operación de contraseña.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     * @param nuevaPassword Contrase?a que se guardar? tras validar la recuperaci?n.
     */
    public void restablecerPassword(String codigo, String nuevaPassword) {
        ejecutar(() -> {
            restClient.post()
                    .uri("/v1/auth/reset-password")
                    .body(Map.of("codigo", codigo, "nuevaPassword", nuevaPassword))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        });
    }

    /**
     * Verifica la operación de correo electrónico.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     *
     * @return resultado de la operación de usuarios auth.
     */
    public Usuario verificarCorreo(String codigo) {
        return ejecutar(() -> restClient.post()
                .uri("/v1/auth/verify-email")
                .body(Map.of("codigo", codigo))
                .retrieve()
                .body(Usuario.class));
    }

    /**
     * Ejecuta la operación de usuarios auth solicitada.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     *
     * @return resultado de la operación de usuarios auth.
     */
    public Usuario perfil(String token) {
        return ejecutar(() -> restClient.get()
                .uri("/v1/usuarios/perfil")
                .header(HttpHeaders.AUTHORIZATION, portador(token))
                .retrieve()
                .body(Usuario.class));
    }

    /**
     * Actualiza la operación de perfil.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param datos Datos recibidos para consultar o actualizar el recurso.
     *
     * @return resultado de la operación de usuarios auth.
     */
    public Usuario actualizarPerfil(String token, DatosPerfil datos) {
        return ejecutar(() -> restClient.patch()
                .uri("/v1/usuarios/perfil")
                .header(HttpHeaders.AUTHORIZATION, portador(token))
                .body(cuerpoPerfil(datos))
                .retrieve()
                .body(Usuario.class));
    }

    /**
     * Elimina la operación de perfil.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     */
    public void eliminarPerfil(String token) {
        ejecutar(() -> {
            restClient.delete()
                    .uri("/v1/usuarios/perfil")
                    .header(HttpHeaders.AUTHORIZATION, portador(token))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        });
    }

    /**
     * Lista la operación de usuarios.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    public List<Usuario> listarUsuarios(String token) {
        return ejecutar(() -> restClient.get()
                .uri("/v1/usuarios/admin")
                .header(HttpHeaders.AUTHORIZATION, portador(token))
                .retrieve()
                .body(new ParameterizedTypeReference<List<Usuario>>() {
                }));
    }

    /**
     * Actualiza la operación de usuario.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param datos Datos recibidos para consultar o actualizar el recurso.
     *
     * @return resultado de la operación de usuarios auth.
     */
    public Usuario actualizarUsuario(String token, String id, DatosPerfil datos) {
        return ejecutar(() -> restClient.put()
                .uri("/v1/usuarios/admin/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, portador(token))
                .body(cuerpoPerfil(datos))
                .retrieve()
                .body(Usuario.class));
    }

    /**
     * Cambia la operación de estado.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     *
     * @return resultado de la operación de usuarios auth.
     */
    public Usuario cambiarEstado(String token, String id, String estado) {
        return ejecutar(() -> restClient.patch()
                .uri("/v1/usuarios/admin/{id}/estado", id)
                .header(HttpHeaders.AUTHORIZATION, portador(token))
                .body(Map.of("estado", estado))
                .retrieve()
                .body(Usuario.class));
    }

    /**
     * Restablece la operación de contraseña de usuario.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param nuevaPassword Contrase?a que se guardar? tras validar la recuperaci?n.
     */
    public void restablecerPasswordDeUsuario(String token, String id, String nuevaPassword) {
        ejecutar(() -> {
            restClient.put()
                    .uri("/v1/usuarios/admin-password-reset/{id}", id)
                    .header(HttpHeaders.AUTHORIZATION, portador(token))
                    .body(Map.of("nuevaPassword", nuevaPassword))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        });
    }

    /**
     * Elimina la operación de usuario.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     * @param id Identificador del recurso que se consulta, crea o modifica.
     */
    public void eliminarUsuario(String token, String id) {
        ejecutar(() -> {
            restClient.delete()
                    .uri("/v1/usuarios/admin/{id}", id)
                    .header(HttpHeaders.AUTHORIZATION, portador(token))
                    .retrieve()
                    .toBodilessEntity();
            return null;
        });
    }

    /**
     * Ejecuta la operación de usuarios auth solicitada.
     *
     * @param llamada Solicitud remota que se ejecuta en el microservicio.
     *
     * @return resultado de la operación de usuarios auth.
     *
     * @throws UsuariosAuthException si falla la comunicación con el servicio de autenticación.
     */
    private <T> T ejecutar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (RestClientResponseException ex) {
            throw new UsuariosAuthException(ex.getStatusCode().value(), mensajeDeError(ex), ex);
        } catch (ResourceAccessException ex) {
            throw new UsuariosAuthException(502, SERVICIO_NO_DISPONIBLE, ex);
        }
    }

    /**
     * Gestiona la operación de de error.
     *
     * @param ex Excepci?n capturada cuyo estado y mensaje se convierten en respuesta.
     *
     * @return texto resultante de la operación.
     */
    private String mensajeDeError(RestClientResponseException ex) {
        String cuerpo = ex.getResponseBodyAsString();
        if (cuerpo != null && !cuerpo.isBlank()) {
            try {
                JsonNode raiz = objectMapper.readTree(cuerpo);
                if (raiz.hasNonNull("message")) {
                    return raiz.get("message").asText();
                }
                JsonNode detalle = raiz.get("detail");
                if (detalle != null) {
                    if (detalle.isTextual()) {
                        return detalle.asText();
                    }
                    if (detalle.isArray() && !detalle.isEmpty()) {
                        JsonNode primero = detalle.get(0);
                        return mensajeDeValidacion(campoDe(primero), primero.path("msg").asText());
                    }
                }
            } catch (JsonProcessingException ignored) {
                // Se usa el mensaje generico segun el codigo de estado.
            }
        }
        return switch (ex.getStatusCode().value()) {
            case 400 -> "Los datos enviados no son válidos.";
            case 401 -> "Credenciales inválidas o sesión caducada.";
            case 403 -> "No tienes permisos para realizar esta acción.";
            case 404 -> "No se ha encontrado el recurso solicitado.";
            case 409 -> "Ya existe una cuenta con ese correo electrónico.";
            case 422 -> "Revisa los datos del formulario.";
            default -> "Ha ocurrido un error inesperado. Inténtalo de nuevo.";
        };
    }

    /**
     * Gestiona la operación de de.
     *
     * @param error Error capturado que se convierte en una respuesta controlada.
     *
     * @return texto resultante de la operación.
     */
    private static String campoDe(JsonNode error) {
        JsonNode ubicacion = error.get("loc");
        String campo = "";
        if (ubicacion != null && ubicacion.isArray()) {
            for (JsonNode parte : ubicacion) {
                if (parte.isTextual() && !"body".equals(parte.asText())) {
                    campo = parte.asText();
                }
            }
        }
        return campo;
    }

    /**
     * Gestiona la operación de de validacion.
     *
     * @param campo Nombre del campo que produjo el error de validaci?n.
     * @param mensajeTecnico Detalle t?cnico del fallo, destinado al registro interno.
     *
     * @return texto resultante de la operación.
     */
    private static String mensajeDeValidacion(String campo, String mensajeTecnico) {
        String tecnico = mensajeTecnico == null ? "" : mensajeTecnico.toLowerCase();
        if (tecnico.contains("valid email")) {
            return "Introduce un correo electrónico válido.";
        }
        if (tecnico.contains("at least 8 characters")) {
            return "La contraseña debe tener al menos 8 caracteres.";
        }
        if (tecnico.contains("at least 16 characters")) {
            return "El código no es válido.";
        }
        if (tecnico.contains("field required")) {
            return "Hay campos obligatorios sin completar.";
        }
        return switch (campo) {
            case "correo" -> "Introduce un correo electrónico válido.";
            case "password", "nuevaPassword" -> "La contraseña debe tener al menos 8 caracteres.";
            case "codigo" -> "El código no es válido o ha caducado.";
            case "nombre" -> "El nombre es obligatorio.";
            case "empresa" -> "Indica el nombre de tu empresa.";
            case "tipoServicio" -> "Indica el tipo de servicio.";
            default -> "Revisa los datos del formulario.";
        };
    }

    /**
     * Ejecuta la operación de usuarios auth solicitada.
     *
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     *
     * @return texto resultante de la operación.
     */
    private static String portador(String token) {
        return "Bearer " + token;
    }

    /**
     * Gestiona la operación de perfil.
     *
     * @param datos Datos recibidos para consultar o actualizar el recurso.
     *
     * @return resultado de la operación de usuarios auth.
     */
    private static Map<String, Object> cuerpoPerfil(DatosPerfil datos) {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("nombre", datos.nombre());
        cuerpo.put("direccion", datos.direccion());
        if (datos.empresa() != null) {
            cuerpo.put("empresa", datos.empresa());
        }
        cuerpo.put("tipoServicio", datos.tipoServicio());
        cuerpo.put("descripcionServicio", datos.descripcionServicio());
        return cuerpo;
    }

    /**
     * Elimina la barra final de la ruta indicada, si existe.
     *
     * @param valor Valor que se valida o se asigna al campo correspondiente.
     *
     * @return texto resultante de la operación.
     */
    private static String sinBarraFinal(String valor) {
        String resultado = valor == null || valor.isBlank() ? "http://localhost:8000" : valor.trim();
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    /**
     * Datos editables de un usuario (perfil propio o edición desde administración).
     *
     * @param nombre nombre que se mostrará en el perfil
     * @param direccion dirección asociada al usuario
     * @param empresa empresa asociada al usuario, si corresponde
     * @param tipoServicio tipo de servicio ofrecido por el usuario
     * @param descripcionServicio descripción del servicio ofrecido
     */
    public record DatosPerfil(
            String nombre,
            String direccion,
            String empresa,
            String tipoServicio,
            String descripcionServicio) {

        /**
         * Crea una instancia de {@code DatosPerfil} con los valores especificados.
         *
         * @param nombre Nombre visible de la cuenta, producto o recurso.
         * @param direccion Direcci?n postal asociada al perfil de usuario.
         * @param tipoServicio Categor?a del servicio que ofrece el proveedor.
         * @param descripcionServicio Descripci?n del servicio que ofrece el proveedor.
         */
        public DatosPerfil(String nombre, String direccion, String tipoServicio, String descripcionServicio) {
            this(nombre, direccion, null, tipoServicio, descripcionServicio);
        }
    }
}
