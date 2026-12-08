from typing import Any

from beanie import PydanticObjectId

from app.core.clock import utc_now
from app.models.enums import Estado, Rol
from app.models.user import User


def normalize_email(email: str) -> str:
    """Normaliza el correo para comparaciones sin espacios ni diferencias de caso.

    Args:
        email: Dirección de correo original.

    Returns:
        Correo recortado y convertido a minúsculas.
    """
    return email.lower().strip()


class UserRepository:
    """Persistencia de usuarios y operaciones sobre sus credenciales."""

    async def create(
        self,
        *,
        nombre: str,
        correo: str,
        password_hash: str,
        rol: Rol,
        estado: Estado = Estado.ACTIVO,
        email_verificado: bool = False,
        direccion: str | None = None,
        empresa: str | None = None,
        tipo_servicio: str | None = None,
        descripcion_servicio: str | None = None,
    ) -> User:
        """Crea un usuario y genera la clave normalizada del correo.

        Args:
            nombre: Nombre visible de la cuenta.
            correo: Dirección de correo original.
            password_hash: Hash de la contraseña, nunca el texto claro.
            rol: Rol inicial de la cuenta.
            estado: Estado inicial; por defecto activo.
            email_verificado: Indica si el correo ya fue verificado.
            direccion: Dirección postal opcional.
            empresa: Empresa asociada a un proveedor.
            tipo_servicio: Categoría del servicio ofrecido por proveedor.
            descripcion_servicio: Descripción opcional del servicio.

        Returns:
            Usuario insertado en MongoDB.
        """
        user = User(
            nombre=nombre,
            correo=correo,
            correo_normalizado=normalize_email(correo),
            password_hash=password_hash,
            rol=rol,
            estado=estado,
            email_verificado=email_verificado,
            direccion=direccion,
            empresa=empresa,
            tipo_servicio=tipo_servicio,
            descripcion_servicio=descripcion_servicio,
        )
        return await user.insert()

    async def get_by_email(self, correo: str) -> User | None:
        """Busca un usuario por correo normalizado.

        Args:
            correo: Dirección de correo introducida por el usuario.

        Returns:
            Usuario encontrado o `None`.
        """
        return await User.find_one(User.correo_normalizado == normalize_email(correo))

    async def get_by_id(self, user_id: str) -> User | None:
        """Busca un usuario por ObjectId, rechazando IDs mal formados.

        Args:
            user_id: Identificador textual de la cuenta.

        Returns:
            Usuario encontrado o `None` si el ID no es válido o no existe.
        """
        if not PydanticObjectId.is_valid(user_id):
            return None
        return await User.get(PydanticObjectId(user_id))

    async def list_all(self) -> list[User]:
        """Devuelve todas las cuentas almacenadas."""
        return await User.find_all().to_list()

    async def update(self, user: User, data: dict[str, Any]) -> User:
        """Aplica los campos recibidos, actualiza la fecha y persiste el usuario.

        Args:
            user: Documento que se va a modificar.
            data: Campos internos del modelo y sus nuevos valores.

        Returns:
            Documento actualizado.
        """
        for key, value in data.items():
            setattr(user, key, value)
        user.updated_at = utc_now()
        await user.save()
        return user

    async def delete(self, user: User) -> None:
        """Elimina el documento de usuario indicado.

        Args:
            user: Documento de la cuenta que se elimina.
        """
        await user.delete()

    async def bump_token_version(self, user: User) -> User:
        """Incrementa la versión de token para invalidar sesiones anteriores.

        Args:
            user: Documento de usuario cuya sesión debe revocarse.

        Returns:
            Usuario con la nueva versión persistida.
        """
        user.token_version += 1
        user.updated_at = utc_now()
        await user.save()
        return user
