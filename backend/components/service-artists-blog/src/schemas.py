from datetime import datetime

from pydantic import BaseModel, ConfigDict, Field


class ApiModel(BaseModel):
    """Modelo base que acepta nombres Python y alias del contrato HTTP."""

    model_config = ConfigDict(populate_by_name=True)


class SocialLinks(ApiModel):
    """Enlaces públicos opcionales asociados a un artista."""

    instagram: str | None = None
    twitter: str | None = None
    web: str | None = None


class Song(ApiModel):
    """Canción destacada y, opcionalmente, su álbum y URI de Spotify."""

    titulo: str
    album: str | None = None
    uri_spotify: str | None = Field(default=None, alias="uriSpotify")


class ArtistSummary(ApiModel):
    """Datos mínimos para mostrar un artista en listados."""

    id: str
    nombre: str
    imagen: str | None = None


class ArtistDetail(ArtistSummary):
    """Ficha completa del artista, incluidas relaciones y repertorio."""

    biografia: str
    redes_sociales: SocialLinks = Field(
        default_factory=SocialLinks, alias="redesSociales"
    )
    eventos_vinculados: list[str] = Field(
        default_factory=list, alias="eventosVinculados"
    )
    canciones_destacadas: list[Song] = Field(
        default_factory=list, alias="cancionesDestacadas"
    )


class ArtistRegistration(ApiModel):
    """Datos aceptados al crear o reemplazar una ficha de artista."""

    nombre: str
    biografia: str
    imagen: str | None = None
    redes_sociales: dict[str, str] = Field(
        default_factory=dict, alias="redesSociales"
    )
    eventos_vinculados: list[str] = Field(
        default_factory=list, alias="eventosVinculados"
    )


class ArtistBatchRequest(ApiModel):
    """Identificadores de artistas solicitados en una consulta por lotes."""

    ids: list[str]


class ArticleSummary(ApiModel):
    """Campos públicos de una publicación para listados y cabeceras."""

    id: str
    titulo: str
    resumen: str
    imagen: str | None = None
    autor: str
    fecha_publicacion: datetime = Field(alias="fechaPublicacion")


class ArticleDetail(ArticleSummary):
    """Publicación completa, incluido el contenido del artículo."""

    contenido: str


class ArticleRegistration(ApiModel):
    """Contenido validado que se requiere para publicar un artículo."""

    titulo: str = Field(min_length=3, max_length=160)
    resumen: str = Field(min_length=10, max_length=500)
    imagen: str | None = None
    autor: str = Field(min_length=1, max_length=120)
    contenido: str = Field(min_length=20)
