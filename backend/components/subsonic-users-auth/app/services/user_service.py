from app.core.exceptions import ForbiddenError, ValidationError
from app.models.enums import Rol
from app.models.user import User
from app.repositories.user_repository import UserRepository
from app.schemas.user import UsuarioEdicion


class UserService:
    """Gestiona las operaciones de perfil disponibles para el propio usuario."""

    def __init__(self, users: UserRepository | None = None):
        """Inicializa el servicio con un repositorio inyectado o el predeterminado.

        Args:
            users: Repositorio de usuarios, opcional para facilitar la inyección
                de dependencias y las pruebas.
        """
        self.users = users or UserRepository()

    async def update_profile(self, user: User, data: UsuarioEdicion) -> User:
        """Actualiza el perfil y restringe los datos de empresa a proveedores.

        Args:
            user: Usuario autenticado cuyo perfil se va a modificar.
            data: Campos de perfil enviados por el usuario.

        Returns:
            El usuario actualizado y persistido.

        Raises:
            ForbiddenError: Si una cuenta no proveedora intenta editar la empresa.
            ValidationError: Si un proveedor intenta dejar vacía su empresa.
        """
        update_data = data.model_dump(exclude_unset=True, by_alias=False)
        if "empresa" in update_data:
            if user.rol != Rol.PROVEEDOR:
                raise ForbiddenError("Solo los proveedores pueden editar su empresa")
            if not update_data["empresa"] or not update_data["empresa"].strip():
                raise ValidationError("El nombre de la empresa no puede estar vacío")
        return await self.users.update(user, update_data)

    async def delete_profile(self, user: User) -> None:
        """Elimina de la persistencia el perfil indicado.

        Args:
            user: Usuario autenticado que ha solicitado eliminar su cuenta.
        """
        await self.users.delete(user)
