import asyncio
import unittest
from unittest.mock import patch

from src.config import Settings
from src.main import create_app
from src.schemas import ArtistDetail
from src.seed_demo_artists import (
    DEMO_ARTISTS,
    LEGACY_BIOGRAPHY,
    limpiar_biografias_obsoletas,
    seed_demo_artists,
    seed_demo_artists_if_empty,
)


class FakeResult:
    """Resultado mínimo que simula la cantidad de documentos modificados."""

    def __init__(self, modified_count=0):
        """Guarda el número de modificaciones que devolverá la colección falsa."""
        self.modified_count = modified_count


class FakeCollection:
    """Colección MongoDB simulada para probar el sembrado sin infraestructura."""

    def __init__(self, existing_count=0, legacy_biographies=0):
        """Prepara estado inicial y listas para registrar operaciones."""
        self.existing_count = existing_count
        self.replacements = []
        self.updates = []
        self.legacy_biographies = legacy_biographies

    def count_documents(self, query):
        """Devuelve el tamaño configurado para la consulta simulada."""
        return self.existing_count

    def replace_one(self, query, replacement, upsert):
        """Registra los parámetros de una operación de reemplazo/upsert."""
        self.replacements.append((query, replacement, upsert))

    def update_many(self, query, update):
        """Registra la actualización masiva y devuelve su resultado simulado."""
        self.updates.append((query, update))
        return FakeResult(self.legacy_biographies)


class FakeClient:
    """Cliente MongoDB falso que permite comprobar el cierre del recurso."""

    def __init__(self):
        """Inicializa el cliente como abierto."""
        self.closed = False

    def close(self):
        """Marca el cliente como cerrado para verificar el ciclo de vida."""
        self.closed = True


class DemoArtistSeedTests(unittest.TestCase):
    """Comprueba carga inicial, limpieza y compatibilidad de las fichas demo."""

    def test_seed_contains_the_six_demo_artists(self):
        """Verifica que los datos iniciales incluyen los seis artistas previstos."""
        self.assertEqual(
            {artist["nombre"] for artist in DEMO_ARTISTS},
            {
                "Adam Beyer",
                "Amelie Lens",
                "Boris Brejcha",
                "Carl Cox",
                "Charlotte de Witte",
                "Nina Kraviz",
            },
        )

    def test_seed_upserts_only_demo_records(self):
        """Verifica que el sembrado solo reemplaza documentos identificados como demo."""
        collection = FakeCollection()

        count = seed_demo_artists(collection)

        self.assertEqual(count, 6)
        self.assertEqual(len(collection.replacements), 6)
        for query, replacement, upsert in collection.replacements:
            self.assertEqual(query, {"_id": replacement["_id"]})
            self.assertTrue(replacement["_id"].startswith("demo-"))
            self.assertTrue(upsert)

    def test_seed_runs_only_for_an_empty_artist_collection(self):
        """Evita insertar fichas demo cuando ya existe contenido en la colección."""
        empty_collection = FakeCollection()
        populated_collection = FakeCollection(existing_count=1)

        self.assertEqual(seed_demo_artists_if_empty(empty_collection), 6)
        self.assertEqual(seed_demo_artists_if_empty(populated_collection), 0)
        self.assertEqual(len(populated_collection.replacements), 0)

    def test_backend_lifespan_seeds_using_its_configured_database(self):
        """Comprueba que el ciclo de vida usa la base configurada y cierra MongoDB."""
        settings = Settings(
            mongodb_url="mongodb://team-database:27017",
            mongodb_database="subsonic_test",
            jwt_secret=None,
            jwt_algorithm="HS256",
        )
        client = FakeClient()
        collection = FakeCollection()
        app = create_app(settings)

        async def run_lifespan():
            """Ejecuta el contexto de vida de FastAPI para la prueba."""
            async with app.router.lifespan_context(app):
                pass

        with (
            patch("src.main.connect", return_value=client) as connect,
            patch("src.main.get_database", return_value={"artistas": collection}),
        ):
            asyncio.run(run_lifespan())

        connect.assert_called_once_with(settings)
        self.assertEqual(len(collection.replacements), 6)
        self.assertTrue(client.closed)

    def test_missing_artist_details_are_not_fabricated(self):
        """Mantiene vacíos los datos que no existen en los registros de demostración."""
        for artist in DEMO_ARTISTS:
            self.assertEqual(artist["biografia"], "")
            self.assertEqual(artist["eventosVinculados"], [])
            self.assertEqual(artist["redesSociales"], {})
            self.assertEqual(artist["cancionesDestacadas"], [])

    def test_legacy_biographies_are_cleared_on_every_startup(self):
        """Limpia biografías obsoletas sin volver a sembrar una colección poblada."""
        collection = FakeCollection(existing_count=6, legacy_biographies=6)

        self.assertEqual(limpiar_biografias_obsoletas(collection), 6)
        self.assertEqual(seed_demo_artists_if_empty(collection), 0)
        self.assertEqual(len(collection.updates), 2)
        for query, update in collection.updates:
            self.assertEqual(len(query["_id"]["$in"]), 6)
            self.assertEqual(query["biografia"], LEGACY_BIOGRAPHY)
            self.assertEqual(update, {"$set": {"biografia": ""}})

    def test_seed_records_match_the_public_artist_contract(self):
        """Valida que los documentos demo cumplen el esquema público de artista."""
        for artist_data in DEMO_ARTISTS:
            artist = ArtistDetail.model_validate(artist_data)

            self.assertEqual(artist.id, artist_data["id"])
            self.assertEqual(artist.nombre, artist_data["nombre"])
            self.assertEqual(artist.canciones_destacadas, [])


if __name__ == "__main__":
    unittest.main()
