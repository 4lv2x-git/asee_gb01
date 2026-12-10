"""Rutas HTTP del servicio de consulta y alquiler de espacios."""

import os
import secrets
from typing import List, Optional
from fastapi import FastAPI, Depends, Header, HTTPException, Path, Query, status
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy.orm import Session
from . import models, schemas, crud
from .database import engine, get_db

# Crear tablas al iniciar
models.Base.metadata.create_all(bind=engine)

app = FastAPI(
    title="Gestor de Espacios - Subsonic Festival",
    description=(
        "Módulo encargado de administrar los espacios que los proveedores pueden alquilar "
        "dentro de cada evento. Controla la disponibilidad, precios y vinculación de reservas."
    ),
    version="1.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# DEPENDENCIA DE SEGURIDAD Y ROLES
def verificar_roles(roles_permitidos: List[str]):
    """Construye una dependencia que permite solo los roles especificados.

    Args:
        roles_permitidos: Roles autorizados para una ruta.

    Returns:
        Validador FastAPI que obtiene el rol desde la cabecera de sesión.
    """
    def validador(x_user_role: Optional[str] = Header(default=None, alias="X-User-Role")):
        """Comprueba que la petición incluye un rol autorizado.

        Args:
            x_user_role: Rol recibido en la cabecera `X-User-Role`.

        Returns:
            Rol validado para su uso por la ruta.

        Raises:
            HTTPException: Con estado 401 si falta la cabecera o 403 si no se autoriza.
        """
        if x_user_role is None:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Se requiere una sesión autenticada",
            )
        if x_user_role.lower() not in roles_permitidos:
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail=f"Se requiere uno de los siguientes roles: {', '.join(roles_permitidos)}"
            )
        return x_user_role
    return validador


def verificar_clave_interna(
    x_internal_key: Optional[str] = Header(default=None, alias="X-Internal-Key"),
):
    """Autoriza llamadas de confianza entre microservicios.

    Args:
        x_internal_key: Clave compartida recibida en la cabecera HTTP.

    Raises:
        HTTPException: Si falta la clave configurada o no coincide.
    """
    internal_api_key = os.getenv("INTERNAL_API_KEY")
    if (
        not internal_api_key
        or not x_internal_key
        or not secrets.compare_digest(x_internal_key, internal_api_key)
    ):
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Clave interna inválida",
        )


# RUTAS (/api/grounds)
@app.get(
    "/api/grounds",
    response_model=List[schemas.Espacio],
    tags=["Recintos y Espacios"],
    summary="Listar y buscar espacios"
)
def listar_y_buscar_espacios(
    tipo: Optional[str] = Query(None, description="Filtrar por tipo de espacio o servicio (ej. comida, merchandising)."),
    ubicacion: Optional[str] = Query(None, description="Filtrar por ubicación dentro del festival."),
    precio_max: Optional[float] = Query(None, description="Filtrar por precio máximo de alquiler."),
    db: Session = Depends(get_db)
):
    """Lista espacios filtrados por tipo, ubicación y precio máximo.

    Args:
        tipo: Filtro opcional de tipo o servicio.
        ubicacion: Filtro opcional de ubicación.
        precio_max: Límite opcional de precio.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Espacios coincidentes serializados según el esquema de respuesta.
    """
    return crud.listar_espacios(db, tipo=tipo, ubicacion=ubicacion, precio_max=precio_max)

@app.get(
    "/api/grounds/{ground_id}",
    response_model=schemas.Espacio,
    tags=["Recintos y Espacios"],
    summary="Consultar el detalle de un espacio",
)
def obtener_espacio(
    ground_id: str = Path(..., description="Identificador unico del espacio."),
    db: Session = Depends(get_db),
):
    """Devuelve el detalle de un espacio existente.

    Args:
        ground_id: Identificador único del espacio.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Entidad del espacio serializada por FastAPI.

    Raises:
        HTTPException: Si el espacio no existe.
    """
    return crud.obtener_espacio(db, ground_id)

@app.post(
    "/api/grounds",
    response_model=schemas.Espacio,
    status_code=status.HTTP_201_CREATED,
    tags=["Recintos y Espacios"],
    summary="Registrar un nuevo espacio o recinto",
    dependencies=[Depends(verificar_roles(["admin", "gestor"]))]
)
def registrar_espacio(datos: schemas.EspacioInput, db: Session = Depends(get_db)):
    """Registra un espacio nuevo para un gestor o administrador.

    Args:
        datos: Datos validados del espacio.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Espacio recién creado.
    """
    return crud.crear_espacio(db, datos)

@app.put(
    "/api/grounds/{ground_id}",
    response_model=schemas.Espacio,
    tags=["Recintos y Espacios"],
    summary="Modificar los detalles de un espacio",
    dependencies=[Depends(verificar_roles(["admin", "gestor"]))]
)
def modificar_espacio(
    ground_id: str = Path(..., description="Identificador único del espacio."),
    datos: schemas.EspacioInput = ...,
    db: Session = Depends(get_db)
):
    """Actualiza los datos de un espacio para un gestor o administrador.

    Args:
        ground_id: Identificador del espacio que se modifica.
        datos: Nuevos campos validados del espacio.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Espacio actualizado.

    Raises:
        HTTPException: Si el espacio no existe.
    """
    return crud.actualizar_espacio(db, ground_id, datos)

@app.delete(
    "/api/grounds/{ground_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    tags=["Recintos y Espacios"],
    summary="Eliminar un espacio",
    dependencies=[Depends(verificar_roles(["admin", "gestor"]))]
)
def eliminar_espacio(
    ground_id: str = Path(..., description="Identificador único del espacio."),
    db: Session = Depends(get_db)
):
    """Elimina un espacio existente para un gestor o administrador.

    Args:
        ground_id: Identificador del espacio que se elimina.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Respuesta vacía con estado HTTP 204.

    Raises:
        HTTPException: Si el espacio no existe.
    """
    crud.eliminar_espacio(db, ground_id)
    return None

@app.post(
    "/api/grounds/{ground_id}/alquilar",
    response_model=schemas.Espacio,
    tags=["Recintos y Espacios"],
    summary="Registrar el alquiler de un espacio",
    dependencies=[Depends(verificar_roles(["proveedor"]))]
)
def alquilar_espacio(
    ground_id: str = Path(..., description="Identificador único del espacio."),
    solicitud: schemas.AlquilerRequest = ...,
    db: Session = Depends(get_db)
):
    """Reserva un espacio disponible a nombre del proveedor autenticado.

    Args:
        ground_id: Identificador del espacio que se alquila.
        solicitud: Petición con el identificador del proveedor.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Espacio con la reserva actualizada.

    Raises:
        HTTPException: Si el espacio no existe o ya fue reservado.
    """
    return crud.alquilar_espacio(db, ground_id, solicitud.proveedor_id)


@app.get(
    "/v1/interno/proveedores/{proveedor_id}/espacios",
    response_model=List[schemas.Espacio],
    tags=["Uso Interno"],
    summary="Consultar los espacios reservados por un proveedor",
    dependencies=[Depends(verificar_clave_interna)],
)
def listar_espacios_por_proveedor(
    proveedor_id: str = Path(..., description="Identificador del proveedor."),
    db: Session = Depends(get_db),
):
    """Devuelve las reservas persistidas asociadas al proveedor indicado.

    Args:
        proveedor_id: Identificador de la cuenta proveedora.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Espacios reservados por el proveedor.
    """
    return crud.listar_espacios_por_proveedor(db, proveedor_id)
