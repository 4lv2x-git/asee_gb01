import hashlib
import secrets
from datetime import timedelta
from uuid import uuid4

from jose import JWTError, jwt
from passlib.context import CryptContext

from app.core.clock import utc_now
from app.core.config import get_settings
from app.core.exceptions import UnauthorizedError

pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto", bcrypt__rounds=12)


def hash_password(password: str) -> str:
    """Genera un hash bcrypt de la contraseña.

    Args:
        password: Contraseña en texto claro recibida del usuario.

    Returns:
        Hash seguro apto para persistencia; no conserva el texto original.
    """
    return pwd_context.hash(password)


def verify_password(password: str, password_hash: str) -> bool:
    """Compara una contraseña con el hash bcrypt almacenado.

    Args:
        password: Contraseña candidata.
        password_hash: Hash persistido para el usuario.

    Returns:
        `True` si la contraseña corresponde al hash.
    """
    return pwd_context.verify(password, password_hash)


def hash_code(code: str) -> str:
    """Calcula el SHA-256 de un código de verificación para almacenarlo.

    Args:
        code: Código recibido o generado.

    Returns:
        Representación hexadecimal del hash SHA-256.
    """
    return hashlib.sha256(code.encode("utf-8")).hexdigest()


def generate_verification_code() -> str:
    """Genera un código criptográficamente aleatorio para una sola verificación."""
    return secrets.token_urlsafe(32)


def create_access_token(user_id: str, rol: str, token_version: int) -> tuple[str, dict]:
    """Firma un JWT de acceso con identidad, rol y versión de revocación.

    Args:
        user_id: Identificador del usuario titular del token.
        rol: Rol efectivo del usuario.
        token_version: Versión que permite invalidar tokens anteriores.

    Returns:
        Tupla con el JWT firmado y las claims incluidas en él.
    """
    settings = get_settings()
    issued_at = utc_now()
    expires_at = issued_at + timedelta(minutes=settings.access_token_expire_minutes)
    payload = {
        "sub": user_id,
        "rol": rol,
        "jti": str(uuid4()),
        "iat": int(issued_at.timestamp()),
        "exp": int(expires_at.timestamp()),
        "token_version": token_version,
    }
    token = jwt.encode(payload, settings.jwt_secret, algorithm=settings.jwt_algorithm)
    return token, payload


def decode_token(token: str) -> dict:
    """Verifica la firma del JWT y devuelve sus claims.

    Args:
        token: Token de acceso codificado.

    Returns:
        Claims verificadas del token.

    Raises:
        UnauthorizedError: Si el token no puede verificarse o está mal formado.
    """
    settings = get_settings()
    try:
        return jwt.decode(token, settings.jwt_secret, algorithms=[settings.jwt_algorithm])
    except JWTError as exc:
        raise UnauthorizedError("Token invalido") from exc
