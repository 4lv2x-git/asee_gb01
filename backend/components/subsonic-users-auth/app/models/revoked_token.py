from datetime import datetime

from beanie import Document
from pydantic import Field

from app.core.clock import utc_now


class RevokedToken(Document):
    """Documento de revocación que invalida un JWT antes de su expiración."""
    jti: str
    user_id: str
    expires_at: datetime
    revoked_at: datetime = Field(default_factory=utc_now)

    class Settings:
        """Configuración de la colección MongoDB de tokens revocados."""

        name = "revoked_tokens"
