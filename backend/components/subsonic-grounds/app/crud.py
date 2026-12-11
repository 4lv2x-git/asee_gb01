"""Consultas y operaciones transaccionales para los espacios alquilables."""

from typing import List, Optional
from sqlalchemy.orm import Session
from fastapi import HTTPException, status
from . import models, schemas

def listar_espacios(
    db: Session,
    tipo: Optional[str] = None,
    ubicacion: Optional[str] = None,
    precio_max: Optional[float] = None
) -> List[models.EspacioModel]:
    """Busca espacios aplicando los filtros opcionales recibidos.

    Args:
        db: Sesión SQLAlchemy activa.
        tipo: Texto parcial para filtrar tipo de espacio.
        ubicacion: Texto parcial para filtrar ubicación.
        precio_max: Precio máximo permitido en los resultados.

    Returns:
        Espacios que cumplen todos los filtros indicados.
    """
    query = db.query(models.EspacioModel)

    if tipo:
        query = query.filter(models.EspacioModel.tipo.ilike(f"%{tipo}%"))
    if ubicacion:
        query = query.filter(models.EspacioModel.ubicacion.ilike(f"%{ubicacion}%"))
    if precio_max is not None:
        query = query.filter(models.EspacioModel.precio <= precio_max)

    return query.all()


def listar_espacios_por_proveedor(
    db: Session,
    proveedor_id: str,
) -> List[models.EspacioModel]:
    """Recupera los espacios asociados a un proveedor concreto.

    Args:
        db: Sesión SQLAlchemy activa.
        proveedor_id: Identificador del proveedor.

    Returns:
        Espacios que tienen asignado el identificador de proveedor recibido.
    """
    return (
        db.query(models.EspacioModel)
        .filter(models.EspacioModel.proveedor_id == proveedor_id)
        .all()
    )


def obtener_espacio(db: Session, ground_id: str) -> models.EspacioModel:
    """Recupera un espacio por ID o comunica que no existe.

    Args:
        db: Sesión SQLAlchemy activa.
        ground_id: Identificador textual del espacio.

    Returns:
        Entidad del espacio encontrado.

    Raises:
        HTTPException: Con estado 404 cuando el espacio no existe.
    """
    espacio = db.query(models.EspacioModel).filter(models.EspacioModel.id == ground_id).first()
    if not espacio:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Espacio no encontrado"
        )
    return espacio

def crear_espacio(db: Session, datos: schemas.EspacioInput) -> models.EspacioModel:
    """Crea un espacio y confirma la transacción en la base de datos.

    Args:
        db: Sesión SQLAlchemy activa.
        datos: Campos validados del nuevo espacio.

    Returns:
        Entidad persistida y recargada.
    """
    nuevo = models.EspacioModel(
        evento_id=datos.evento_id,
        tipo=datos.tipo,
        dimensiones=datos.dimensiones,
        ubicacion=datos.ubicacion,
        servicios_incluidos=datos.servicios_incluidos or [],
        precio=datos.precio,
        estado=datos.estado
    )
    db.add(nuevo)
    db.commit()
    db.refresh(nuevo)
    return nuevo

def actualizar_espacio(db: Session, ground_id: str, datos: schemas.EspacioInput) -> models.EspacioModel:
    """Reemplaza los datos editables de un espacio existente.

    Args:
        db: Sesión SQLAlchemy activa.
        ground_id: Identificador del espacio que se actualiza.
        datos: Nuevos datos validados del espacio.

    Returns:
        Entidad actualizada y recargada.

    Raises:
        HTTPException: Con estado 404 cuando el espacio no existe.
    """
    espacio = obtener_espacio(db, ground_id)
    espacio.evento_id = datos.evento_id
    espacio.tipo = datos.tipo
    espacio.dimensiones = datos.dimensiones
    espacio.ubicacion = datos.ubicacion
    espacio.servicios_incluidos = datos.servicios_incluidos or []
    espacio.precio = datos.precio
    espacio.estado = datos.estado

    db.commit()
    db.refresh(espacio)
    return espacio

def eliminar_espacio(db: Session, ground_id: str) -> None:
    """Elimina un espacio y confirma el cambio.

    Args:
        db: Sesión SQLAlchemy activa.
        ground_id: Identificador del espacio que se elimina.

    Raises:
        HTTPException: Con estado 404 cuando el espacio no existe.
    """
    espacio = obtener_espacio(db, ground_id)
    db.delete(espacio)
    db.commit()

def alquilar_espacio(db: Session, ground_id: str, proveedor_id: str) -> models.EspacioModel:
    """Reserva un espacio disponible a nombre del proveedor indicado.

    Args:
        db: Sesión SQLAlchemy activa.
        ground_id: Identificador del espacio que se quiere reservar.
        proveedor_id: Identificador del proveedor que realiza el alquiler.

    Returns:
        Espacio actualizado con estado reservado y proveedor asignado.

    Raises:
        HTTPException: Con estado 404 si no existe o 409 si ya no está disponible.
    """
    espacio = obtener_espacio(db, ground_id)
    if espacio.estado != models.EstadoEspacio.disponible:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="El espacio no se encuentra disponible para alquilar"
        )
    espacio.estado = models.EstadoEspacio.reservado
    espacio.proveedor_id = proveedor_id

    db.commit()
    db.refresh(espacio)
    return espacio