from typing import Annotated

from fastapi import APIRouter, Depends, status

from app.api.deps import get_current_user, get_token_payload
from app.models.user import User
from app.schemas.auth import EmailRequest, LoginRequest, TokenResponse, VerifyEmailRequest, ResetPasswordRequest
from app.schemas.common import MessageResponse
from app.schemas.user import Usuario, UsuarioRegistro, user_to_schema
from app.services.auth_service import AuthService

router = APIRouter(prefix="/auth", tags=["Autenticacion y Registro"])


@router.post("/register", response_model=Usuario, status_code=status.HTTP_201_CREATED)
async def register(data: UsuarioRegistro) -> Usuario:
    """Registra cliente o proveedor y devuelve su representación pública.

    Args:
        data: Datos validados de la nueva cuenta.

    Returns:
        Usuario creado, sin información confidencial.
    """
    user = await AuthService().register(data)
    return user_to_schema(user)


@router.post("/login", response_model=TokenResponse)
async def login(data: LoginRequest) -> TokenResponse:
    """Autentica las credenciales y devuelve un token de acceso.

    Args:
        data: Correo y contraseña de acceso.

    Returns:
        Token Bearer y duración en segundos.
    """
    return await AuthService().login(data)


@router.post("/logout", response_model=MessageResponse)
async def logout(payload: Annotated[dict, Depends(get_token_payload)]) -> MessageResponse:
    """Revoca el token actual para cerrar la sesión.

    Args:
        payload: Claims validadas del token de la petición.

    Returns:
        Confirmación del cierre de sesión.
    """
    await AuthService().logout(payload)
    return MessageResponse(message="Sesion cerrada correctamente")


@router.get("/verify", response_model=MessageResponse)
async def verify(_user: Annotated[User, Depends(get_current_user)]) -> MessageResponse:
    """Confirma que el token identifica a un usuario autenticado y activo.

    Args:
        _user: Usuario resuelto y validado por la dependencia de autenticación.

    Returns:
        Mensaje que confirma la validez del token.
    """
    return MessageResponse(message="Token valido")


@router.post("/forgot-password", response_model=MessageResponse)
async def forgot_password(data: EmailRequest) -> MessageResponse:
    """Solicita el inicio de recuperación sin revelar si el correo existe.

    Args:
        data: Dirección de correo asociada a la cuenta.

    Returns:
        Mensaje genérico de aceptación de la solicitud.
    """
    await AuthService().forgot_password(str(data.correo))
    return MessageResponse(message="Si el correo existe, se enviara un enlace de recuperacion")

@router.post("/reset-password", response_model=MessageResponse)
async def reset_password(data: ResetPasswordRequest) -> MessageResponse:
    """Cambia la contraseña usando un código de recuperación válido.

    Args:
        data: Código y nueva contraseña.

    Returns:
        Confirmación de que la contraseña se actualizó.
    """
    await AuthService().reset_password(str(data.codigo), str(data.nuevaPassword))
    return MessageResponse(message="Contraseña cambiada correctamente")


@router.post("/verify-email", response_model=Usuario)
async def verify_email(data: VerifyEmailRequest) -> Usuario:
    """Marca como verificado el correo asociado al código recibido.

    Args:
        data: Código de verificación de correo.

    Returns:
        Usuario actualizado en formato público.
    """
    user = await AuthService().verify_email(data.codigo)
    return user_to_schema(user)
