from datetime import datetime
from typing import Optional

from beanie import Document
from pydantic import Field

from app.core.clock import utc_now
from app.models.enums import Estado, Rol


class User(Document):
    """Documento Beanie persistido para una cuenta de la plataforma."""
    nombre: str
    correo: str
    correo_normalizado: str
    password_hash: str
    rol: Rol
    estado: Estado = Estado.ACTIVO
    email_verificado: bool = False
    direccion: Optional[str] = None
    empresa: Optional[str] = None
    tipo_servicio: Optional[str] = None
    descripcion_servicio: Optional[str] = None
    token_version: int = 0
    created_at: datetime = Field(default_factory=utc_now)
    updated_at: datetime = Field(default_factory=utc_now)

    class Settings:
        """Configuración de la colección MongoDB asociada al modelo."""

        name = "usuarios"
