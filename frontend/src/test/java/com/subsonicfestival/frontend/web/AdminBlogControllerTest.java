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

import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArticleDetail;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArticleRegistration;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArticleSummary;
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
 * Pruebas automatizadas de administración blog controlador.
 */
@WebMvcTest(AdminBlogController.class)
@Import({Sesion.class, Textos.class})
class AdminBlogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Sesion sesion;

    @MockBean
    private ArtistsBlogApiClient apiClient;

    /**
     * Gestiona la operación de sesión.
     *
     * @return resultado de la operación de la gestión del blog.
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
     * Gestiona la operación de panel lista articles for gestor.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void blogPanelListsArticlesForGestor() throws Exception {
        when(apiClient.listArticles(0, 100)).thenReturn(List.of(
                new ArticleSummary("article-1", "Novedades", "Resumen", null, "Gestor",
                        "2026-01-01T10:00:00Z")));

        mockMvc.perform(get("/admin/blog").session(gestorSession()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-blog"))
                .andExpect(content().string(containsString("Novedades")))
                .andExpect(content().string(containsString("Publicar artículo")));
    }

    /**
     * Gestiona la operación de puede publicar artículo with sesión identidad.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void gestorCanPublishArticleWithSessionIdentity() throws Exception {
        when(apiClient.createArticle(eq("token"), any(ArticleRegistration.class)))
                .thenReturn(new ArticleDetail("article-2", "Nuevo", "Resumen", null, "Gestor",
                        "2026-01-01T10:00:00Z", "Contenido suficientemente largo para publicar."));

        mockMvc.perform(post("/admin/blog")
                        .session(gestorSession())
                        .param("titulo", "Nuevo artículo")
                        .param("resumen", "Resumen suficientemente largo")
                        .param("contenido", "Contenido suficientemente largo para publicar."))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/admin/blog"));

        verify(apiClient).createArticle(eq("token"), any(ArticleRegistration.class));
    }
}
