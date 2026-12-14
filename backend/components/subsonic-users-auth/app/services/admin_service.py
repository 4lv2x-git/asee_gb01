from app.core.security import hash_password
from app.models.enums import Estado
from app.models.user import User
from app.repositories.user_repository import UserRepository
from app.schemas.admin import AdminPasswordReset, EstadoUpdate
from app.schemas.user import UsuarioEdicion
from app.services.user_lookup import get_existing_user


class AdminService:
    """Aplica operaciones administrativas sobre las cuentas de usuario."""

    def __init__(self, users: UserRepository | None = None):
        """Inicializa el servicio con un repositorio de usuarios.

        Args:
            users: Repositorio alternativo, útil para inyección y pruebas.
        """
        self.users = users or UserRepository()

    async def list_users(self) -> list[User]:
        """Devuelve todos los usuarios registrados."""
        return await self.users.list_all()

    async def update_user(self, user_id: str, data: UsuarioEdicion) -> User:
        """Actualiza los campos administrativos de una cuenta existente.

        Args:
            user_id: Identificador de la cuenta que se va a editar.
            data: Campos modificables enviados por el administrador.

        Returns:
            El usuario actualizado y persistido.

        Raises:
            NotFoundError: Si no existe una cuenta con ese identificador.
        """
        user = await get_existing_user(self.users, user_id)
        return await self.users.update(user, data.model_dump(exclude_unset=True, by_alias=False))

    async def delete_user(self, user_id: str) -> None:
        """Revoca los tokens de una cuenta y después elimina el usuario.

        Args:
            user_id: Identificador de la cuenta que se va a eliminar.

        Raises:
            NotFoundError: Si no existe una cuenta con ese identificador.
        """
        user = await get_existing_user(self.users, user_id)
        await self.users.bump_token_version(user)
        await self.users.delete(user)

    async def update_estado(self, user_id: str, data: EstadoUpdate) -> User:
        """Actualiza el estado de la cuenta y revoca tokens al suspenderla.

        Args:
            user_id: Identificador de la cuenta que se va a actualizar.
            data: Nuevo estado solicitado.

        Returns:
            El usuario con el estado actualizado.

        Raises:
            NotFoundError: Si no existe una cuenta con ese identificador.
        """
        user = await get_existing_user(self.users, user_id)
        update_data = {"estado": data.estado}
        if data.estado == Estado.SUSPENDIDO:
            user = await self.users.bump_token_version(user)
        return await self.users.update(user, update_data)

    async def reset_password(self, user_id: str, data: AdminPasswordReset) -> User:
        """Cambia la contraseña de una cuenta y revoca sus tokens actuales.

        Args:
            user_id: Identificador de la cuenta cuya contraseña se cambia.
            data: Nueva contraseña validada por el esquema administrativo.

        Returns:
            El usuario actualizado y persistido.

        Raises:
            NotFoundError: Si no existe una cuenta con ese identificador.
        """
        user = await get_existing_user(self.users, user_id)
        user = await self.users.bump_token_version(user)
        return await self.users.update(user, {"password_hash": hash_password(data.nueva_password)})
