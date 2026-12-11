from pydantic import EmailStr, Field, model_validator

from app.models.enums import Estado, Rol
from app.schemas.common import CamelModel


class Usuario(CamelModel):
    """Representación pública de la cuenta; excluye contraseña y datos internos."""
    id: str
    nombre: str
    correo: EmailStr
    rol: Rol
    estado: Estado
    email_verificado: bool
    direccion: str | None = None
    empresa: str | None = None
    tipo_servicio: str | None = None
    descripcion_servicio: str | None = None


class UsuarioRegistro(CamelModel):
    """Datos permitidos al registrar una cuenta de cliente o proveedor."""
    nombre: str = Field(min_length=1)
    correo: EmailStr
    password: str = Field(min_length=8)
    rol: Rol
    empresa: str | None = Field(default=None, max_length=200)
    tipo_servicio: str | None = None
    descripcion_servicio: str | None = None

    @model_validator(mode="after")
    def validate_role(self):
        """Exige roles registrables y los datos comerciales de un proveedor."""
        if self.rol not in {Rol.CLIENTE, Rol.PROVEEDOR}:
            raise ValueError("Solo se permite registrar cliente o proveedor")
        if self.rol == Rol.PROVEEDOR and not self.tipo_servicio:
            raise ValueError("tipoServicio es obligatorio para proveedores")
        if self.rol == Rol.PROVEEDOR and not (self.empresa and self.empresa.strip()):
            raise ValueError("empresa es obligatoria para proveedores")
        return self


class UsuarioEdicion(CamelModel):
    """Campos opcionales que se pueden modificar en un perfil o cuenta."""
    nombre: str | None = Field(default=None, min_length=1)
    direccion: str | None = None
    empresa: str | None = Field(default=None, max_length=200)
    tipo_servicio: str | None = None
    descripcion_servicio: str | None = None


def user_to_schema(user) -> Usuario:
    """Convierte un documento Beanie en la respuesta pública de usuario.

    Args:
        user: Documento persistido de la cuenta.

    Returns:
        Modelo de respuesta sin hash de contraseña ni token interno.
    """
    return Usuario(
        id=str(user.id),
        nombre=user.nombre,
        correo=user.correo,
        rol=user.rol,
        estado=user.estado,
        email_verificado=user.email_verificado,
        direccion=user.direccion,
        empresa=user.empresa,
        tipo_servicio=user.tipo_servicio,
        descripcion_servicio=user.descripcion_servicio,
    )
