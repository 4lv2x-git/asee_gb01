package com.subsonicfestival.frontend.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.subsonicfestival.frontend.web.EventosClient.Evento;
import com.subsonicfestival.frontend.web.EventosClient.EventoCreacion;
import com.subsonicfestival.frontend.web.dto.TokenResponse;
import com.subsonicfestival.frontend.web.dto.Usuario;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas MVC de los permisos y validaciones del panel de administración de festivales.
 */
@WebMvcTest(AdminEventosController.class)
@Import({Sesion.class, Textos.class})
class AdminEventosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Sesion sesion;

    @MockBean
    private EventosClient eventosClient;

    /**
     * Crea una sesión HTTP autenticada con el rol de gestor para las peticiones del test.
     *
     * @return sesión preparada con un usuario gestor y un token válido
     */
    private MockHttpSession gestorSession() {
        MockHttpSession httpSession = new MockHttpSession();
        sesion.iniciar(
                httpSession,
                new TokenResponse("token", "Bearer", 3600),
                new Usuario("gestor-1", "Gestor", "gestor@example.com", "gestor", "activo", true,
                        null, null, null));
        return httpSession;
    }

    /**
     * Comprueba que un gestor puede abrir el panel y consultar festivales.
     *
     * @throws Exception si MockMvc no puede ejecutar la petición simulada
     */
    @Test
    void gestorCanAccessFestivalManagement() throws Exception {
        when(eventosClient.listar()).thenReturn(List.of(
                new Evento("event-1", "Festival", null, "2027-06-18T12:00:00",
                        "2027-06-20T23:00:00", null, null, "borrador", 1000)));

        mockMvc.perform(get("/admin/eventos").session(gestorSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-eventos"))
                .andExpect(content().string(containsString("Crear festival")))
                .andExpect(content().string(containsString("Festival")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        containsString("action=\"/logout\""))));
    }

    /**
     * Comprueba que un gestor puede crear un festival con coordenadas geográficas.
     *
     * @throws Exception si MockMvc no puede ejecutar la petición simulada
     */
    @Test
    void gestorCanCreateFestivalWithCoordinates() throws Exception {
        when(eventosClient.crear(eq("token"), any(EventoCreacion.class))).thenReturn(null);

        mockMvc.perform(post("/admin/eventos")
                        .session(gestorSession())
                        .param("nombre", "Festival nuevo")
                        .param("fechaInicio", "2027-06-18T12:00")
                        .param("fechaFin", "2027-06-20T23:00")
                        .param("ciudad", "Madrid")
                        .param("pais", "España")
                        .param("latitud", "40.4168")
                        .param("longitud", "-3.7038")
                        .param("estado", "borrador"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/admin/eventos"));

        verify(eventosClient).crear(eq("token"), any(EventoCreacion.class));
    }

    /**
     * Comprueba que se rechaza un festival cuya fecha de fin precede a la de inicio.
     *
     * @throws Exception si MockMvc no puede ejecutar la petición simulada
     */
    @Test
    void festivalEndMustNotPrecedeStart() throws Exception {
        mockMvc.perform(post("/admin/eventos")
                        .session(gestorSession())
                        .param("nombre", "Festival inválido")
                        .param("fechaInicio", "2027-06-20T23:00")
                        .param("fechaFin", "2027-06-18T12:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-eventos"))
                .andExpect(content().string(containsString("La fecha de fin debe ser posterior")));
    }
}
