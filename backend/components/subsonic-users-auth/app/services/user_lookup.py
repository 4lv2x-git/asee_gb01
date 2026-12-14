"""Funciones compartidas para resolver usuarios desde el repositorio."""

from app.core.exceptions import NotFoundError
from app.models.user import User
from app.repositories.user_repository import UserRepository


async def get_existing_user(users: UserRepository, user_id: str) -> User:
    """Obtiene un usuario o lanza el error de dominio correspondiente.

    Args:
        users: Repositorio que consulta la persistencia de usuarios.
        user_id: Identificador del usuario que se quiere recuperar.

    Returns:
        El usuario encontrado.

    Raises:
        NotFoundError: Si no existe un usuario con el identificador indicado.
    """
    user = await users.get_by_id(user_id)
    if not user:
        raise NotFoundError("Usuario no encontrado")
    return user
