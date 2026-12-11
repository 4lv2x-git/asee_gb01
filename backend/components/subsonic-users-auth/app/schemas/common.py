from typing import Any

from pydantic import BaseModel, ConfigDict


def to_camel(value: str) -> str:
    """Convierte un nombre Python con guiones bajos a lower camel case.

    Args:
        value: Nombre de campo en snake_case.

    Returns:
        Nombre equivalente en camelCase para la API.
    """
    parts = value.split("_")
    return parts[0] + "".join(part.capitalize() for part in parts[1:])


class CamelModel(BaseModel):
    """Modelo Pydantic común con alias camelCase y carga desde atributos."""
    model_config = ConfigDict(alias_generator=to_camel, populate_by_name=True, from_attributes=True)


class ErrorResponse(BaseModel):
    """Estructura uniforme de los errores devueltos por la API."""
    code: str
    message: str
    details: dict[str, Any] = {}


class MessageResponse(BaseModel):
    """Respuesta sencilla con un mensaje informativo."""
    message: str
