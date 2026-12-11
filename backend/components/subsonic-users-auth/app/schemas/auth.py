from pydantic import EmailStr, Field

from app.schemas.common import CamelModel


class LoginRequest(CamelModel):
    """Credenciales validadas para iniciar sesión."""
    correo: EmailStr
    password: str


class TokenResponse(CamelModel):
    """Token Bearer y su duración devueltos tras autenticar."""
    access_token: str
    token_type: str = "bearer"
    expires_in: int


class EmailRequest(CamelModel):
    """Solicitud que identifica una cuenta mediante su correo."""
    correo: EmailStr


class VerifyEmailRequest(CamelModel):
    """Código presentado para verificar la dirección de correo."""
    codigo: str = Field(min_length=1)

class ResetPasswordRequest(CamelModel):
    """Código de recuperación y nueva contraseña solicitada."""
    nuevaPassword: str = Field(min_length=8)
    codigo: str = Field(min_length=16)