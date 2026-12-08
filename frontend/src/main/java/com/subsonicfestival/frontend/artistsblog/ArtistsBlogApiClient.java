package com.subsonicfestival.frontend.artistsblog;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Cliente HTTP para consultar y administrar artistas y artículos del blog.
 */
@Component
public class ArtistsBlogApiClient {

    private static final ParameterizedTypeReference<List<ArtistSummary>> ARTIST_LIST =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<Song>> SONG_LIST =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<ArticleSummary>> ARTICLE_LIST =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    /**
     * Crea un cliente para comunicarse con el servicio de artistas y blog.
     *
     * @param builder constructor configurado para crear el cliente HTTP
     * @param baseUrl URL base del servicio de artistas y blog
     */
    public ArtistsBlogApiClient(
            RestClient.Builder builder,
            @Value("${gateway.artists-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    /**
     * Recupera los artistas disponibles en el catálogo.
     *
     * @return artistas disponibles
     */
    public List<ArtistSummary> listArtists() {
        return get("/v1/artistas", ARTIST_LIST, false);
    }

    /**
     * Recupera los datos de un artista por su identificador.
     *
     * @param artistId identificador del artista que se desea consultar
     *
     * @return datos del artista, o {@code null} si el servicio indica que no existe
     */
    public ArtistDetail getArtist(String artistId) {
        return get("/v1/artistas/{artistId}", ArtistDetail.class, true, artistId);
    }

    /**
     * Recupera las canciones destacadas de un artista.
     *
     * @param artistId identificador del artista cuyas canciones se consultan
     *
     * @return canciones asociadas al artista
     */
    public List<Song> getArtistSongs(String artistId) {
        return get("/v1/artistas/{artistId}/canciones", SONG_LIST, false, artistId);
    }

    /**
     * Recupera una página de artículos del blog.
     *
     * @param skip cantidad de artículos que se omiten antes de iniciar la página
     * @param limit cantidad máxima de artículos que se devuelven
     *
     * @return artículos de la página solicitada
     */
    public List<ArticleSummary> listArticles(int skip, int limit) {
        return get(
                "/v1/blog?skip={skip}&limit={limit}",
                ARTICLE_LIST,
                false,
                skip,
                limit);
    }

    /**
     * Recupera un artículo por su identificador.
     *
     * @param articleId identificador del artículo que se desea consultar
     *
     * @return datos del artículo, o {@code null} si el servicio indica que no existe
     */
    public ArticleDetail getArticle(String articleId) {
        return get("/v1/blog/{articleId}", ArticleDetail.class, true, articleId);
    }

    /**
     * Publica un artículo en el blog.
     *
     * @param token token de autenticación del usuario administrador
     * @param article datos del artículo que se publicará
     *
     * @return artículo creado con los datos confirmados por el servicio
     *
     * @throws ArtistsBlogApiException si falla la comunicación con el servicio de artistas y blog.
     */
    public ArticleDetail createArticle(String token, ArticleRegistration article) {
        try {
            return restClient.post()
                    .uri("/v1/blog/admin")
                    .headers(headers -> headers.setBearerAuth(token))
                    .body(article)
                    .retrieve()
                    .body(ArticleDetail.class);
        } catch (RestClientException exception) {
            throw new ArtistsBlogApiException(exception);
        }
    }

    /**
     * Registra un artista en el catálogo.
     *
     * @param token token de autenticación del usuario administrador
     * @param artist datos del artista que se registrará
     *
     * @return artista creado con los datos confirmados por el servicio
     *
     * @throws ArtistsBlogApiException si falla la comunicación con el servicio de artistas y blog.
     */
    public ArtistDetail createArtist(String token, ArtistRegistration artist) {
        try {
            return restClient.post()
                    .uri("/v1/artistas/admin")
                    .headers(headers -> headers.setBearerAuth(token))
                    .body(artist)
                    .retrieve()
                    .body(ArtistDetail.class);
        } catch (RestClientException exception) {
            throw new ArtistsBlogApiException(exception);
        }
    }

    /**
     * Elimina un artículo del blog.
     *
     * @param token token de autenticación del usuario administrador
     * @param articleId identificador del artículo que se eliminará
     *
     * @throws ArtistsBlogApiException si falla la comunicación con el servicio de artistas y blog.
     */
    public void deleteArticle(String token, String articleId) {
        try {
            restClient.delete()
                    .uri("/v1/blog/admin/{articleId}", articleId)
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new ArtistsBlogApiException(exception);
        }
    }

    /**
     * Elimina un artista del catálogo.
     *
     * @param token token de autenticación del usuario administrador
     * @param artistId identificador del artista que se eliminará
     *
     * @throws ArtistsBlogApiException si falla la comunicación con el servicio de artistas y blog.
     */
    public void deleteArtist(String token, String artistId) {
        try {
            restClient.delete()
                    .uri("/v1/artistas/admin/{artistId}", artistId)
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new ArtistsBlogApiException(exception);
        }
    }

    /**
     * Envía una solicitud GET y convierte el cuerpo de la respuesta al tipo indicado.
     *
     * @param path ruta del recurso solicitado
     * @param responseType tipo de respuesta esperado
     * @param missingIsNull indica si una respuesta 404 debe convertirse en {@code null}
     * @param uriVariables valores que sustituyen las variables de la ruta
     *
     * @return cuerpo de la respuesta convertido al tipo solicitado
     *
     * @throws ArtistsBlogApiException si falla la comunicación con el servicio de artistas y blog.
     */
    private <T> T get(
            String path,
            Class<T> responseType,
            boolean missingIsNull,
            Object... uriVariables) {
        try {
            return restClient.get()
                    .uri(path, uriVariables)
                    .retrieve()
                    .body(responseType);
        } catch (HttpClientErrorException.NotFound exception) {
            if (missingIsNull) {
                return null;
            }
            throw new ArtistsBlogApiException(exception);
        } catch (RestClientException exception) {
            throw new ArtistsBlogApiException(exception);
        }
    }

    /**
     * Envía una solicitud GET y convierte el cuerpo al tipo parametrizado indicado.
     *
     * @param path ruta del recurso solicitado
     * @param responseType referencia al tipo parametrizado de la respuesta
     * @param missingIsNull indica si una respuesta 404 debe convertirse en {@code null}
     * @param uriVariables valores que sustituyen las variables de la ruta
     *
     * @return cuerpo de la respuesta convertido al tipo solicitado
     *
     * @throws ArtistsBlogApiException si falla la comunicación con el servicio de artistas y blog.
     */
    private <T> T get(
            String path,
            ParameterizedTypeReference<T> responseType,
            boolean missingIsNull,
            Object... uriVariables) {
        try {
            return restClient.get()
                    .uri(path, uriVariables)
                    .retrieve()
                    .body(responseType);
        } catch (HttpClientErrorException.NotFound exception) {
            if (missingIsNull) {
                return null;
            }
            throw new ArtistsBlogApiException(exception);
        } catch (RestClientException exception) {
            throw new ArtistsBlogApiException(exception);
        }
    }

    /**
     * Información resumida de un artista para el catálogo web.
     *
     * @param id identificador único del artista
     * @param nombre nombre público del artista
     * @param imagen URL de la imagen representativa del artista
     */
    public record ArtistSummary(String id, String nombre, String imagen) {}

    /**
     * Información detallada de un artista, sus canciones y eventos.
     *
     * @param id identificador único del artista
     * @param nombre nombre público del artista
     * @param imagen URL de la imagen representativa del artista
     * @param biografia texto biográfico del artista
     * @param redesSociales enlaces del artista en redes sociales
     * @param eventosVinculados eventos vinculados al artista
     * @param cancionesDestacadas canciones seleccionadas para destacar al artista
     */
    public record ArtistDetail(
            String id,
            String nombre,
            String imagen,
            String biografia,
            SocialLinks redesSociales,
            List<String> eventosVinculados,
            List<Song> cancionesDestacadas) {

        public ArtistDetail {
            redesSociales =
                    redesSociales == null ? new SocialLinks(null, null, null) : redesSociales;
            eventosVinculados =
                    eventosVinculados == null ? List.of() : List.copyOf(eventosVinculados);
            cancionesDestacadas =
                    cancionesDestacadas == null ? List.of() : List.copyOf(cancionesDestacadas);
        }
    }

    /**
     * Enlaces de redes sociales asociados a un artista.
     *
     * @param instagram URL de Instagram.
     * @param twitter URL de Twitter.
     * @param web sitio web.
     */
    public record SocialLinks(String instagram, String twitter, String web) {}

    /**
     * Datos de una canción destacada de un artista.
     *
     * @param titulo título.
     * @param album álbum.
     * @param uriSpotify URI de Spotify.
     */
    public record Song(String titulo, String album, String uriSpotify) {}

    /**
     * Información resumida de un artículo del blog.
     *
     * @param id identificador único del artículo
     * @param titulo título del artículo
     * @param resumen extracto del contenido
     * @param imagen URL de la imagen del artículo
     * @param autor nombre de quien escribió el artículo
     * @param fechaPublicacion fecha en que se publicó el artículo
     */
    public record ArticleSummary(
            String id,
            String titulo,
            String resumen,
            String imagen,
            String autor,
            String fechaPublicacion) {}

    /**
     * Información completa de un artículo del blog.
     *
     * @param id identificador único del artículo
     * @param titulo título.
     * @param resumen resumen.
     * @param imagen URL de la imagen.
     * @param autor valor de autor asociado al tipo ArticleDetail.
     * @param fechaPublicacion valor de fechaPublicacion asociado al tipo ArticleDetail.
     * @param contenido contenido.
     */
    public record ArticleDetail(
            String id,
            String titulo,
            String resumen,
            String imagen,
            String autor,
            String fechaPublicacion,
            String contenido) {}

    /**
     * Datos necesarios para publicar un artículo del blog.
     *
     * @param titulo título.
     * @param resumen resumen.
     * @param imagen URL de la imagen.
     * @param autor valor de autor asociado al tipo ArticleRegistration.
     * @param contenido contenido.
     */
    public record ArticleRegistration(
            String titulo,
            String resumen,
            String imagen,
            String autor,
            String contenido) {}

    /**
     * Datos necesarios para publicar un artista.
     *
     * @param nombre nombre.
     * @param biografia biografía.
     * @param imagen URL de la imagen.
     * @param redesSociales enlaces a redes sociales.
     * @param eventosVinculados eventos asociados.
     */
    public record ArtistRegistration(
            String nombre,
            String biografia,
            String imagen,
            SocialLinks redesSociales,
            List<String> eventosVinculados) {}
}
