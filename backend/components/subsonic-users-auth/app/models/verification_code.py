from datetime import datetime

from beanie import Document
from pydantic import Field

from app.core.clock import utc_now
from app.models.enums import TipoCodigo


class VerificationCode(Document):
    """Código de un solo uso para verificar correos o restablecer contraseñas."""
    user_id: str
    tipo: TipoCodigo
    code_hash: str
    expires_at: datetime
    used: bool = False
    created_at: datetime = Field(default_factory=utc_now)

    class Settings:
        """Configuración de la colección MongoDB de códigos temporales."""

        name = "verification_codes"
