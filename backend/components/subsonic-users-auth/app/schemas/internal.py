from app.schemas.common import CamelModel


class RolVerificacionResponse(CamelModel):
    """Resultado de la comprobación interna de rol de un usuario."""
    id: str
    rol_valido: bool
