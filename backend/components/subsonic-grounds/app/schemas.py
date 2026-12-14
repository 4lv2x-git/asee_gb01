"""Esquemas de validación y serialización de espacios y alquileres."""

from typing import List, Optional
from pydantic import BaseModel, ConfigDict, Field
from .models import EstadoEspacio

class EspacioInput(BaseModel):
    """Datos necesarios para crear o actualizar un espacio alquilable."""

    evento_id: str
    tipo: str
    dimensiones: str
    ubicacion: Optional[str] = None
    servicios_incluidos: Optional[List[str]] = Field(default_factory=list)
    precio: float
    estado: EstadoEspacio = EstadoEspacio.disponible

class Espacio(BaseModel):
    """Representación de un espacio devuelta por la API."""

    id: str
    evento_id: str
    tipo: str
    dimensiones: str
    ubicacion: Optional[str] = None
    servicios_incluidos: List[str] = Field(default_factory=list)
    precio: float
    estado: EstadoEspacio
    proveedor_id: Optional[str] = None

    model_config = ConfigDict(from_attributes=True)

class AlquilerRequest(BaseModel):
    """Solicitud para asociar un espacio disponible con un proveedor."""

    proveedor_id: str = Field(..., description="Identificador del proveedor que realiza la reserva.")