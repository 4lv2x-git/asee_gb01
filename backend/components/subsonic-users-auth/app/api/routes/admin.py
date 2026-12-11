from typing import Annotated

from fastapi import APIRouter, Depends, Response, status

from app.api.deps import require_admin
from app.models.user import User
from app.schemas.admin import AdminPasswordReset, EstadoUpdate
from app.schemas.common import MessageResponse
from app.schemas.user import Usuario, UsuarioEdicion, user_to_schema
from app.services.admin_service import AdminService

router = APIRouter(prefix="/usuarios", tags=["Administracion"])


@router.get("/admin", response_model=list[Usuario])
async def list_users(_admin: Annotated[User, Depends(require_admin)]) -> list[Usuario]:
    """Lista las cuentas para el panel administrativo.

    Args:
        _admin: Usuario autenticado que supera la autorización administrativa.

    Returns:
        Usuarios serializados sin hashes ni credenciales.
    """
    return [user_to_schema(user) for user in await AdminService().list_users()]


@router.put("/admin/{user_id}", response_model=Usuario)
async def update_user(
    user_id: str,
    data: UsuarioEdicion,
    _admin: Annotated[User, Depends(require_admin)],
) -> Usuario:
    """Actualiza los datos editables de una cuenta existente.

    Args:
        user_id: Identificador de la cuenta que se edita.
        data: Campos de usuario que se deben actualizar.
        _admin: Usuario autenticado con rol administrativo.

    Returns:
        Cuenta actualizada en formato público.
    """
    user = await AdminService().update_user(user_id, data)
    return user_to_schema(user)


@router.delete("/admin/{user_id}", status_code=status.HTTP_204_NO_CONTENT)
async def delete_user(user_id: str, _admin: Annotated[User, Depends(require_admin)]) -> Response:
    """Elimina una cuenta y revoca sus tokens activos.

    Args:
        user_id: Identificador de la cuenta que se elimina.
        _admin: Usuario autenticado con rol administrativo.

    Returns:
        Respuesta vacía con estado 204.
    """
    await AdminService().delete_user(user_id)
    return Response(status_code=status.HTTP_204_NO_CONTENT)


@router.patch("/admin/{user_id}/estado", response_model=Usuario)
async def update_estado(
    user_id: str,
    data: EstadoUpdate,
    _admin: Annotated[User, Depends(require_admin)],
) -> Usuario:
    """Cambia el estado de una cuenta; la suspensión invalida sus sesiones.

    Args:
        user_id: Identificador de la cuenta que se actualiza.
        data: Estado solicitado.
        _admin: Usuario autenticado con rol administrativo.

    Returns:
        Cuenta con su estado actualizado.
    """
    user = await AdminService().update_estado(user_id, data)
    return user_to_schema(user)


@router.put("/admin-password-reset/{user_id}", response_model=MessageResponse)
async def reset_password(
    user_id: str,
    data: AdminPasswordReset,
    _admin: Annotated[User, Depends(require_admin)],
) -> MessageResponse:
    """Restablece la contraseña de un usuario desde el panel administrativo.

    Args:
        user_id: Identificador de la cuenta afectada.
        data: Nueva contraseña validada.
        _admin: Usuario autenticado con rol administrativo.

    Returns:
        Confirmación del cambio de contraseña.
    """
    await AdminService().reset_password(user_id, data)
    return MessageResponse(message="Password modificada correctamente")
