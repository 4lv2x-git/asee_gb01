import secrets
from datetime import datetime, timezone
from typing import Annotated, Callable

from fastapi import Depends, Header
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from app.clients.spaces_client import SpacesClient
from app.core.clock import utc_now
from app.core.config import get_settings
from app.core.exceptions import ForbiddenError, UnauthorizedError
from app.core.security import decode_token
from app.models.enums import Estado, Rol
from app.models.user import User
from app.repositories.revoked_token_repository import RevokedTokenRepository
from app.repositories.user_repository import UserRepository

bearer = HTTPBearer(auto_error=False)


async def get_token_payload(
    credentials: Annotated[HTTPAuthorizationCredentials | None, Depends(bearer)],
) -> dict:
    """Extrae, verifica y comprueba la vigencia del JWT Bearer.

    Args:
        credentials: Credenciales Bearer opcionales extraídas por FastAPI.

    Returns:
        Claims del token válido.

    Raises:
        UnauthorizedError: Si falta el token, no es válido o ha expirado.
    """
    if not credentials:
        raise UnauthorizedError("Token no recibido")
    payload = decode_token(credentials.credentials)
    if "exp" not in payload or datetime.fromtimestamp(int(payload["exp"]), timezone.utc) < utc_now():
        raise UnauthorizedError("Token expirado")
    return payload


async def get_current_user(payload: Annotated[dict, Depends(get_token_payload)]) -> User:
    """Resuelve el usuario activo y comprueba revocación y versión de token.

    Args:
        payload: Claims previamente validadas del JWT.

    Returns:
        Usuario autenticado asociado a las claims.

    Raises:
        UnauthorizedError: Si falta identidad, el token fue revocado o no hay usuario.
        ForbiddenError: Si el usuario está suspendido.
    """
    jti = payload.get("jti")
    user_id = payload.get("sub")
    if not jti or not user_id:
        raise UnauthorizedError("Token invalido")
    if await RevokedTokenRepository().exists(jti):
        raise UnauthorizedError("Token revocado")
    user = await UserRepository().get_by_id(user_id)
    if not user:
        raise UnauthorizedError("Usuario no encontrado")
    if user.estado != Estado.ACTIVO:
        raise ForbiddenError("Usuario suspendido")
    if payload.get("token_version", 0) != user.token_version:
        raise UnauthorizedError("Token revocado")
    return user


def require_roles(*roles: Rol) -> Callable:
    """Crea una dependencia que limita el acceso a los roles indicados.

    Args:
        *roles: Roles autorizados para la operación.

    Returns:
        Dependencia FastAPI que valida el rol del usuario autenticado.
    """
    async def dependency(user: Annotated[User, Depends(get_current_user)]) -> User:
        """Devuelve el usuario si su rol está entre los permitidos."""
        if user.rol not in roles:
            raise ForbiddenError("Rol insuficiente")
        return user

    return dependency


require_admin = require_roles(Rol.ADMIN, Rol.GESTOR)
require_proveedor = require_roles(Rol.PROVEEDOR)


async def require_internal(x_internal_key: Annotated[str | None, Header(alias="X-Internal-Key")] = None) -> None:
    """Valida la clave compartida que protege las rutas internas.

    Args:
        x_internal_key: Valor de la cabecera `X-Internal-Key`.

    Raises:
        ForbiddenError: Si la clave falta o no coincide con la configurada.
    """
    if not x_internal_key or not secrets.compare_digest(x_internal_key, get_settings().internal_api_key):
        raise ForbiddenError("Clave interna invalida")


def get_spaces_client() -> SpacesClient:
    """Proporciona el cliente HTTP del servicio de espacios a FastAPI."""
    return SpacesClient()
