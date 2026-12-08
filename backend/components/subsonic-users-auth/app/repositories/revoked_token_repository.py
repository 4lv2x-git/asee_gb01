from datetime import datetime

from app.models.revoked_token import RevokedToken


class RevokedTokenRepository:
    """Acceso persistente a los identificadores de sesión revocados."""

    async def create(self, *, jti: str, user_id: str, expires_at: datetime) -> RevokedToken:
        """Registra un token revocado con su titular y fecha de expiración.

        Args:
            jti: Identificador único incluido en el JWT.
            user_id: Identificador de la cuenta propietaria del token.
            expires_at: Instante a partir del cual el token ya no sería válido.

        Returns:
            Documento de revocación insertado.
        """
        revoked = RevokedToken(jti=jti, user_id=user_id, expires_at=expires_at)
        return await revoked.insert()

    async def exists(self, jti: str) -> bool:
        """Comprueba si el identificador de token ya está revocado.

        Args:
            jti: Identificador único incluido en el JWT.

        Returns:
            `True` si existe un registro de revocación.
        """
        return await RevokedToken.find_one(RevokedToken.jti == jti) is not None
