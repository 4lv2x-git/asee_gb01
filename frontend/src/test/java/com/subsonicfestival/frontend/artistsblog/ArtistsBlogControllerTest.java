package com.subsonicfestival.frontend.artistsblog;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArticleDetail;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArticleSummary;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArtistDetail;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArtistSummary;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.SocialLinks;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.Song;
import com.subsonicfestival.frontend.web.Sesion;
import com.subsonicfestival.frontend.web.Textos;
import com.subsonicfestival.frontend.web.dto.TokenResponse;
import com.subsonicfestival.frontend.web.dto.Usuario;

/**
 * Pruebas automatizadas de artistas blog controlador.
 */
@WebMvcTest(ArtistsBlogController.class)
@Import({Sesion.class, Textos.class})
class ArtistsBlogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Sesion sesion;

    @MockBean
    private ArtistsBlogApiClient apiClient;

    /**
     * artista la operación de catálogo representa enlaces to artista detalles.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void artistCatalogRendersLinksToArtistDetails() throws Exception {
        when(apiClient.listArtists())
                .thenReturn(List.of(new ArtistSummary("artist-1", "Nova Kills", null)));

        mockMvc.perform(get("/artistas"))
                .andExpect(status().isOk())
                .andExpect(view().name("artists-blog/artists"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Nova Kills")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/artistas/artist-1")));
    }

    /**
     * artista la operación de detalle representa biografía canciones y eventos.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void artistDetailRendersBiographySongsAndEvents() throws Exception {
        when(apiClient.getArtist("artist-1"))
                .thenReturn(new ArtistDetail(
                        "artist-1",
                        "Nova Kills",
                        null,
                        "Biografía de prueba",
                        new SocialLinks(null, null, null),
                        List.of("event-1"),
                        List.of()));
        when(apiClient.getArtistSongs("artist-1"))
                .thenReturn(List.of(new Song("Primer sencillo", "Álbum", null)));

        mockMvc.perform(get("/artistas/artist-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("artists-blog/artist-detail"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Biografía de prueba")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Primer sencillo")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event-1")));
    }

    /**
     * Gestiona la operación de catálogo representa articles y paginación.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void blogCatalogRendersArticlesAndPagination() throws Exception {
        when(apiClient.listArticles(0, 10))
                .thenReturn(List.of(new ArticleSummary(
                        "article-1",
                        "Novedades del festival",
                        "Resumen",
                        null,
                        "Redacción",
                        "2026-01-01T10:00:00Z")));

        mockMvc.perform(get("/blog").param("skip", "0").param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("artists-blog/blog"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Novedades del festival")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/blog/article-1")));
    }

    /**
     * heredado la operación de estático catálogo urls representa the thymeleaf páginas.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void legacyStaticCatalogUrlsRenderTheThymeleafPages() throws Exception {
        mockMvc.perform(get("/artistas.html"))
                .andExpect(status().isOk())
                .andExpect(view().name("artists-blog/artists"));

        mockMvc.perform(get("/blog.html"))
                .andExpect(status().isOk())
                .andExpect(view().name("artists-blog/blog"));
    }

    /**
     * rol la operación de navegación is rendered on artistas y blog páginas.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void roleNavigationIsRenderedOnArtistsAndBlogPages() throws Exception {
        when(apiClient.listArtists()).thenReturn(List.of());
        when(apiClient.listArticles(0, 10)).thenReturn(List.of());

        MockHttpSession session = sessionFor("admin");

        mockMvc.perform(get("/artistas").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Panel de gestión")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/admin\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("class=\"user-chip\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Usuario")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">Gestor</span>")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("images/User.png"))));

        mockMvc.perform(get("/blog").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Panel de gestión")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/admin\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("class=\"user-chip\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">Gestor</span>")));
    }

    /**
     * Gestiona la operación de recibe solo su producto enlace y cliente recibe no gestión enlace.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void providerGetsOnlyItsProductLinkAndCustomerGetsNoManagementLink() throws Exception {
        when(apiClient.listArtists()).thenReturn(List.of());
        when(apiClient.listArticles(0, 10)).thenReturn(List.of());

        mockMvc.perform(get("/artistas").session(sessionFor("proveedor")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Mis productos")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "href=\"/proveedor/productos\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">Proveedor</span>")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Panel de gestión"))));

        mockMvc.perform(get("/blog").session(sessionFor("cliente")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("class=\"user-chip\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">Cliente</span>")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Panel de gestión"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Mis productos"))));
    }

    /**
     * vacío la operación de catálogos representa útiles vacío estados.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void emptyCatalogsRenderHelpfulEmptyStates() throws Exception {
        when(apiClient.listArtists()).thenReturn(List.of());
        when(apiClient.listArticles(0, 10)).thenReturn(List.of());

        mockMvc.perform(get("/artistas"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "Aún no hay artistas disponibles")));

        mockMvc.perform(get("/blog"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "Aún no hay artículos publicados")));
    }

    /**
     * artículo la operación de detalle representa completo contenido.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void articleDetailRendersFullContent() throws Exception {
        when(apiClient.getArticle("article-1"))
                .thenReturn(new ArticleDetail(
                        "article-1",
                        "Novedades del festival",
                        "Resumen",
                        null,
                        "Redacción",
                        "2026-01-01T10:00:00Z",
                        "Contenido completo"));

        mockMvc.perform(get("/blog/article-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("artists-blog/article-detail"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Contenido completo")));
    }

    /**
     * Gestiona la operación de rechaza paginación fuera the OpenAPI API límites.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void blogRejectsPaginationOutsideTheOpenApiLimits() throws Exception {
        mockMvc.perform(get("/blog").param("skip", "0").param("limit", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("artists-blog/request-error"));
    }

    /**
     * artista la operación de search filtros the catálogo por name.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void artistSearchFiltersTheCatalogByName() throws Exception {
        when(apiClient.listArtists())
                .thenReturn(List.of(
                        new ArtistSummary("artist-1", "Nova Kills", null),
                        new ArtistSummary("artist-2", "Lunar Tide", null)));

        mockMvc.perform(get("/artistas").param("q", "nova"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Nova Kills")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Lunar Tide"))));
    }

    /**
     * Gestiona la operación de artista returns not found.
     *
     * @throws Exception si la operación no puede completarse correctamente.
     */
    @Test
    void missingArtistReturnsNotFound() throws Exception {
        when(apiClient.getArtist("missing")).thenReturn(null);

        mockMvc.perform(get("/artistas/missing"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("artists-blog/request-error"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Artista no encontrado")));
        verify(apiClient).getArtist("missing");
    }

    /**
     * sesión la operación de for.
     *
     * @param role Rol que se asigna o verifica para la cuenta.
     *
     * @return resultado de la operación de artistas y blog controller.
     */
    private MockHttpSession sessionFor(String role) {
        MockHttpSession session = new MockHttpSession();
        sesion.iniciar(
                session,
                new TokenResponse("test-token", "Bearer", 3600),
                new Usuario("user-1", "Usuario", "user@example.com", role, "activo",
                        true, null, null, null, null));
        return session;
    }
}
