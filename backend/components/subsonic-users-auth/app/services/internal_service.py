from app.models.enums import Estado, Rol
from app.repositories.user_repository import UserRepository


class InternalService:
    """Operaciones de consulta usadas por servicios internos autenticados."""

    def __init__(self, users: UserRepository | None = None):
        """Inicializa el repositorio de usuarios que se consultará.

        Args:
            users: Repositorio opcional para inyección o pruebas.
        """
        self.users = users or UserRepository()

    async def verificar_rol(self, user_id: str, rol_esperado: Rol) -> bool:
        """Comprueba que una cuenta existente y activa tiene el rol esperado.

        Args:
            user_id: Identificador de la cuenta consultada.
            rol_esperado: Rol con el que se compara la cuenta.

        Returns:
            `True` si la cuenta está activa y su rol coincide.
        """
        user = await self.users.get_by_id(user_id)
        if not user or user.estado == Estado.SUSPENDIDO:
            return False
        return user.rol == rol_esperado
