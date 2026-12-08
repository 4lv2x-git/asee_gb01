from __future__ import annotations

from datetime import datetime, timezone
from typing import Any

from bson import ObjectId
from pymongo import ReturnDocument
from pymongo.collection import Collection

from src.schemas import ArticleRegistration, ArtistRegistration


def _with_public_id(document: dict[str, Any]) -> dict[str, Any]:
    """Convierte `_id` de MongoDB en el campo público `id`.

    Args:
        document: Documento recuperado de una colección.

    Returns:
        Copia del documento con un identificador serializable como texto.
    """
    result = dict(document)
    identifier = result.pop("_id", None)
    result["id"] = str(result.get("id", identifier))
    return result


def _id_filter(identifier: str) -> dict[str, Any]:
    """Genera un filtro que admite ObjectId y los identificadores heredados.

    Args:
        identifier: Identificador recibido por la API.

    Returns:
        Filtro MongoDB compatible con `_id` y con el campo `id` histórico.
    """
    candidates: list[Any] = [identifier]
    if ObjectId.is_valid(identifier):
        candidates.append(ObjectId(identifier))
    return {"$or": [{"_id": value} for value in candidates] + [{"id": identifier}]}


class ArtistRepository:
    """Persistencia MongoDB de las fichas de artistas."""

    def __init__(self, collection: Collection) -> None:
        """Asocia el repositorio a la colección de artistas.

        Args:
            collection: Colección MongoDB que almacena las fichas.
        """
        self._collection = collection

    def list(self) -> list[dict[str, Any]]:
        """Lista artistas ordenados por nombre con sus campos de resumen."""
        return [
            _with_public_id(document)
            for document in self._collection.find(
                {}, {"nombre": 1, "imagen": 1}
            ).sort("nombre", 1)
        ]

    def get(self, artist_id: str) -> dict[str, Any] | None:
        """Busca la ficha completa de un artista por su identificador.

        Args:
            artist_id: Identificador público o identificador MongoDB.

        Returns:
            Documento normalizado o `None` si no existe.
        """
        document = self._collection.find_one(_id_filter(artist_id))
        return _with_public_id(document) if document else None

    def get_many(self, artist_ids: list[str]) -> list[dict[str, Any]]:
        """Recupera varias fichas usando identificadores actuales o heredados.

        Args:
            artist_ids: Identificadores que se quieren buscar.

        Returns:
            Documentos encontrados normalizados; lista vacía si no hay IDs.
        """
        if not artist_ids:
            return []
        candidates: list[Any] = list(artist_ids)
        candidates.extend(
            ObjectId(value) for value in artist_ids if ObjectId.is_valid(value)
        )
        query = {
            "$or": [
                {"_id": {"$in": candidates}},
                {"id": {"$in": artist_ids}},
            ]
        }
        return [
            _with_public_id(document)
            for document in self._collection.find(query)
        ]

    def create(self, artist: ArtistRegistration) -> dict[str, Any]:
        """Inserta una ficha nueva y devuelve el documento con su ID público.

        Args:
            artist: Datos validados para registrar.

        Returns:
            Documento insertado con el identificador generado por MongoDB.
        """
        document = artist.model_dump(by_alias=True, exclude_none=True)
        result = self._collection.insert_one(document)
        document["id"] = str(result.inserted_id)
        return document

    def update(
        self, artist_id: str, artist: ArtistRegistration
    ) -> dict[str, Any] | None:
        """Reemplaza los campos editables de una ficha existente.

        Args:
            artist_id: Identificador de la ficha que se va a actualizar.
            artist: Nuevos datos validados de la ficha.

        Returns:
            Ficha actualizada o `None` si no se encontró.
        """
        document = artist.model_dump(by_alias=True, exclude_none=True)
        updated = self._collection.find_one_and_update(
            _id_filter(artist_id),
            {"$set": document},
            return_document=ReturnDocument.AFTER,
        )
        return _with_public_id(updated) if updated else None

    def delete(self, artist_id: str) -> bool:
        """Elimina una ficha y señala si MongoDB encontró el documento.

        Args:
            artist_id: Identificador de la ficha que se va a eliminar.

        Returns:
            `True` si se eliminó una ficha; `False` si no existía.
        """
        return self._collection.delete_one(_id_filter(artist_id)).deleted_count > 0


class ArticleRepository:
    """Persistencia MongoDB de los artículos del blog."""

    def __init__(self, collection: Collection) -> None:
        """Asocia el repositorio a la colección de artículos.

        Args:
            collection: Colección MongoDB que almacena las publicaciones.
        """
        self._collection = collection

    def list(self, skip: int, limit: int) -> list[dict[str, Any]]:
        """Lista publicaciones recientes con paginación y campos de resumen.

        Args:
            skip: Número de documentos que se omiten desde el inicio.
            limit: Máximo de publicaciones que se devuelven.

        Returns:
            Publicaciones normalizadas, ordenadas de más reciente a más antigua.
        """
        documents = (
            self._collection.find(
                {},
                {
                    "titulo": 1,
                    "resumen": 1,
                    "imagen": 1,
                    "autor": 1,
                    "fechaPublicacion": 1,
                },
            )
            .sort("fechaPublicacion", -1)
            .skip(skip)
            .limit(limit)
        )
        return [_with_public_id(document) for document in documents]

    def get(self, article_id: str) -> dict[str, Any] | None:
        """Busca una publicación por su identificador.

        Args:
            article_id: Identificador público o identificador MongoDB.

        Returns:
            Documento normalizado o `None` si no existe.
        """
        document = self._collection.find_one(_id_filter(article_id))
        return _with_public_id(document) if document else None

    def create(self, article: ArticleRegistration) -> dict[str, Any]:
        """Inserta un artículo con fecha UTC de publicación.

        Args:
            article: Contenido validado que se va a publicar.

        Returns:
            Documento insertado con fecha e identificador públicos.
        """
        document = article.model_dump(by_alias=True, exclude_none=True)
        document["fechaPublicacion"] = datetime.now(timezone.utc)
        result = self._collection.insert_one(document)
        document["id"] = str(result.inserted_id)
        return document

    def delete(self, article_id: str) -> bool:
        """Elimina un artículo y señala si existía en la colección.

        Args:
            article_id: Identificador de la publicación que se va a eliminar.

        Returns:
            `True` si se eliminó un artículo; `False` si no existía.
        """
        return self._collection.delete_one(_id_filter(article_id)).deleted_count > 0
