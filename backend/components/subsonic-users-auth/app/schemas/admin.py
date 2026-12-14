from pydantic import Field

from app.models.enums import Estado
from app.schemas.common import CamelModel


class EstadoUpdate(CamelModel):
    """Solicitud administrativa para cambiar el estado de una cuenta."""
    estado: Estado


class AdminPasswordReset(CamelModel):
    """Solicitud administrativa para establecer una nueva contraseña."""
    nueva_password: str = Field(min_length=8)
