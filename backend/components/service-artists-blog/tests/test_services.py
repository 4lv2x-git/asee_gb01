import unittest
from datetime import datetime, timezone

from src.schemas import ArticleRegistration, ArtistRegistration
from src.services import ArtistService, BlogService


class FakeArtistRepository:
    """Repositorio en memoria que controla los resultados del servicio de artistas."""

    def list(self):
        """Devuelve el resumen de artista preparado para la prueba."""
        return [{"id": "artist-1", "nombre": "Artist", "imagen": None}]

    def get(self, artist_id):
        """Devuelve la ficha de ejemplo cuando coincide el ID solicitado."""
        if artist_id != "artist-1":
            return None
        return {
            "id": artist_id,
            "nombre": "Artist",
            "biografia": "Biography",
            "cancionesDestacadas": [{"titulo": "Song"}],
        }

    def get_many(self, artist_ids):
        """Filtra las fichas existentes entre los IDs proporcionados."""
        artists = [self.get(artist_id) for artist_id in artist_ids]
        return [artist for artist in artists if artist is not None]

    def create(self, artist):
        """Simula la creación de una ficha y añade un identificador nuevo."""
        return {
            **artist.model_dump(by_alias=True, exclude_none=True),
            "id": "artist-2",
        }

    def update(self, artist_id, artist):
        """Simula una actualización no encontrada."""
        return None

    def delete(self, artist_id):
        """Simula la eliminación únicamente del artista de prueba."""
        return artist_id == "artist-1"


class FakeArticleRepository:
    """Repositorio en memoria con una publicación de ejemplo."""

    def list(self, skip, limit):
        """Devuelve la publicación de ejemplo para cualquier página."""
        return [
            {
                "id": "article-1",
                "titulo": "News",
                "resumen": "Summary",
                "autor": "Editor",
                "fechaPublicacion": datetime(2026, 1, 1, tzinfo=timezone.utc),
            }
        ]

    def get(self, article_id):
        """Devuelve el artículo completo si coincide su identificador."""
        if article_id != "article-1":
            return None
        return {
            "id": article_id,
            "titulo": "News",
            "resumen": "Summary",
            "contenido": "Full article",
            "autor": "Editor",
            "fechaPublicacion": datetime(2026, 1, 1, tzinfo=timezone.utc),
        }

    def create(self, article):
        """Simula la inserción y asigna ID y fecha de publicación."""
        return {
            **article.model_dump(by_alias=True, exclude_none=True),
            "id": "article-2",
            "fechaPublicacion": datetime(2026, 1, 2, tzinfo=timezone.utc),
        }

    def delete(self, article_id):
        """Simula la eliminación del artículo de prueba."""
        return article_id == "article-1"


class ArtistsServiceTests(unittest.TestCase):
    """Pruebas unitarias de la transformación y reglas del servicio de artistas."""

    def setUp(self):
        """Crea un servicio conectado al repositorio falso."""
        self.service = ArtistService(FakeArtistRepository())

    def test_artist_detail_and_songs(self):
        """Comprueba que se convierten la ficha y las canciones destacadas."""
        artist = self.service.get_artist("artist-1")

        self.assertEqual(artist.nombre, "Artist")
        self.assertEqual(self.service.get_songs("artist-1")[0].titulo, "Song")

    def test_missing_artist_is_not_found(self):
        """Comprueba que las consultas de un artista ausente devuelven None."""
        self.assertIsNone(self.service.get_artist("missing"))
        self.assertIsNone(self.service.get_songs("missing"))

    def test_registration_is_serialized_with_api_field_names(self):
        """Comprueba la creación y los valores predeterminados del contrato público."""
        artist = self.service.create_artist(
            ArtistRegistration(nombre="New", biografia="Biography")
        )

        self.assertEqual(artist.id, "artist-2")
        self.assertEqual(artist.eventos_vinculados, [])


class BlogServiceTests(unittest.TestCase):
    """Pruebas unitarias de las operaciones de consulta y edición del blog."""

    def setUp(self):
        """Crea el servicio del blog con un repositorio falso."""
        self.service = BlogService(FakeArticleRepository())

    def test_article_list_and_detail(self):
        """Comprueba el listado paginado y la obtención del artículo completo."""
        articles = self.service.list_articles(skip=0, limit=10)
        article = self.service.get_article("article-1")

        self.assertEqual(articles[0].titulo, "News")
        self.assertEqual(article.contenido, "Full article")
        self.assertIsNone(self.service.get_article("missing"))

    def test_create_and_delete_article(self):
        """Comprueba la creación del artículo y los resultados de eliminación."""
        article = self.service.create_article(
            ArticleRegistration(
                titulo="New article",
                resumen="A sufficiently long summary",
                autor="Editor",
                contenido="This is a sufficiently long article body.",
            )
        )

        self.assertEqual(article.id, "article-2")
        self.assertEqual(article.autor, "Editor")
        self.assertTrue(self.service.delete_article("article-1"))
        self.assertFalse(self.service.delete_article("missing"))


if __name__ == "__main__":
    unittest.main()
