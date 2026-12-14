from typing import Any


class AppError(Exception):
    """Error de dominio serializable mediante el manejador HTTP global."""

    status_code: int = 500
    code: str = "INTERNAL_ERROR"
    message: str = "Error interno"

    def __init__(self, message: str | None = None, details: dict[str, Any] | None = None):
        """Inicializa el error con mensaje y metadatos opcionales.

        Args:
            message: Mensaje específico que reemplaza al mensaje de clase.
            details: Datos adicionales para incluir en la respuesta API.
        """
        self.message = message or self.message
        self.details = details or {}


class NotFoundError(AppError):
    """Indica que el recurso solicitado no existe."""
    status_code = 404
    code = "NOT_FOUND"
    message = "Recurso no encontrado"


class ConflictError(AppError):
    """Indica que la operación entra en conflicto con el estado actual."""
    status_code = 409
    code = "CONFLICT"
    message = "Conflicto"


class UnauthorizedError(AppError):
    """Indica que faltan credenciales válidas o que han sido revocadas."""
    status_code = 401
    code = "UNAUTHORIZED"
    message = "No autorizado"


class ForbiddenError(AppError):
    """Indica que el usuario autenticado no tiene permiso suficiente."""
    status_code = 403
    code = "FORBIDDEN"
    message = "Prohibido"


class ValidationError(AppError):
    """Indica que los datos o la operación solicitada no son válidos."""
    status_code = 400
    code = "VALIDATION_ERROR"
    message = "Datos no validos"


class BadGatewayError(AppError):
    """Indica que un servicio externo no pudo atender la solicitud."""
    status_code = 502
    code = "BAD_GATEWAY"
    message = "Servicio externo no disponible"
