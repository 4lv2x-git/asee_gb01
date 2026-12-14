from src.repositories import ArtistRepository, ArticleRepository
from src.schemas import (
    ArticleDetail,
    ArticleRegistration,
    ArticleSummary,
    ArtistDetail,
    ArtistRegistration,
    ArtistSummary,
    Song,
)


class ArtistService:
    """Aplica reglas de aplicación y transforma las fichas de artistas."""

    def __init__(self, repository: ArtistRepository) -> None:
        """Inicializa el servicio con su repositorio de artistas.

        Args:
            repository: Adaptador responsable de la persistencia.
        """
        self._repository = repository

    def list_artists(self) -> list[ArtistSummary]:
        """Devuelve los resúmenes de los artistas ordenados por el repositorio."""
        return [
            ArtistSummary.model_validate(artist)
            for artist in self._repository.list()
        ]

    def get_artist(self, artist_id: str) -> ArtistDetail | None:
        """Obtiene el detalle de un artista si existe.

        Args:
            artist_id: Identificador de la ficha solicitada.

        Returns:
            Detalle validado o `None` cuando no se encuentra.
        """
        artist = self._repository.get(artist_id)
        return ArtistDetail.model_validate(artist) if artist else None

    def get_songs(self, artist_id: str) -> list[Song] | None:
        """Devuelve las canciones destacadas de un artista.

        Args:
            artist_id: Identificador de la ficha solicitada.

        Returns:
            Canciones validadas o `None` si no existe el artista.
        """
        artist = self._repository.get(artist_id)
        if artist is None:
            return None
        return [
            Song.model_validate(song)
            for song in artist.get("cancionesDestacadas", [])
        ]

    def get_artists(self, artist_ids: list[str]) -> list[ArtistDetail]:
        """Recupera y valida los detalles para una colección de IDs.

        Args:
            artist_ids: Identificadores de artistas solicitados.

        Returns:
            Detalles encontrados y validados por el esquema de respuesta.
        """
        return [
            ArtistDetail.model_validate(artist)
            for artist in self._repository.get_many(artist_ids)
        ]

    def create_artist(self, artist: ArtistRegistration) -> ArtistDetail:
        """Crea una ficha de artista y valida la respuesta del repositorio.

        Args:
            artist: Datos validados para registrar.

        Returns:
            Ficha creada con su identificador público.
        """
        return ArtistDetail.model_validate(self._repository.create(artist))

    def update_artist(
        self, artist_id: str, artist: ArtistRegistration
    ) -> ArtistDetail | None:
        """Actualiza una ficha y transforma el resultado en detalle público.

        Args:
            artist_id: Identificador de la ficha que se va a modificar.
            artist: Nuevos datos validados para la ficha.

        Returns:
            Detalle actualizado o `None` si no existe la ficha.
        """
        updated = self._repository.update(artist_id, artist)
        return ArtistDetail.model_validate(updated) if updated else None

    def delete_artist(self, artist_id: str) -> bool:
        """Elimina una ficha de artista.

        Args:
            artist_id: Identificador de la ficha que se va a eliminar.

        Returns:
            `True` si se eliminó; `False` si no existía.
        """
        return self._repository.delete(artist_id)


class BlogService:
    """Aplica reglas de aplicación y valida los datos del blog."""

    def __init__(self, repository: ArticleRepository) -> None:
        """Inicializa el servicio con su repositorio de publicaciones.

        Args:
            repository: Adaptador responsable de la persistencia del blog.
        """
        self._repository = repository

    def list_articles(self, skip: int, limit: int) -> list[ArticleSummary]:
        """Devuelve una página de resúmenes de publicaciones.

        Args:
            skip: Número de publicaciones que se omiten.
            limit: Máximo de publicaciones de la página.

        Returns:
            Resúmenes validados de artículos.
        """
        return [
            ArticleSummary.model_validate(article)
            for article in self._repository.list(skip, limit)
        ]

    def get_article(self, article_id: str) -> ArticleDetail | None:
        """Obtiene el detalle de una publicación.

        Args:
            article_id: Identificador del artículo solicitado.

        Returns:
            Detalle validado o `None` si no existe.
        """
        article = self._repository.get(article_id)
        return ArticleDetail.model_validate(article) if article else None

    def create_article(self, article: ArticleRegistration) -> ArticleDetail:
        """Publica un artículo y valida su representación de respuesta.

        Args:
            article: Datos validados de la publicación.

        Returns:
            Detalle del artículo creado.
        """
        return ArticleDetail.model_validate(self._repository.create(article))

    def delete_article(self, article_id: str) -> bool:
        """Elimina una publicación del blog.

        Args:
            article_id: Identificador del artículo que se va a borrar.

        Returns:
            `True` si se eliminó; `False` si no existía.
        """
        return self._repository.delete(article_id)
