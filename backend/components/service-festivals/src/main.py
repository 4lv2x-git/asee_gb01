"""API REST para administrar festivales, escaletas y pases."""

import os
from fastapi import FastAPI, Depends, HTTPException, status, Query
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
import jwt
from sqlalchemy.orm import Session
from typing import Optional
from datetime import datetime
from fastapi.middleware.cors import CORSMiddleware
from . import models, schemas, crud
from .database import engine, get_db

models.Base.metadata.create_all(bind=engine)

app = FastAPI(
    title="Gestor de Eventos (Festivales y Escaleta)",
    version="1.0.0",
    description="Microservicio completo para la gestión de festivales, escaleta y pases según OpenAPI."
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

bearer_scheme = HTTPBearer(auto_error=False)


def require_gestor(
    credentials: Optional[HTTPAuthorizationCredentials] = Depends(bearer_scheme),
):
    """Valida que la petición incluya un JWT de administrador o gestor.

    Args:
        credentials: Credenciales Bearer extraídas por FastAPI.

    Raises:
        HTTPException: Si falta el token, no está configurada su clave,
            es inválido o el usuario no tiene permisos.
    """
    if credentials is None:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Bearer token required",
            headers={"WWW-Authenticate": "Bearer"},
        )
    secret = os.getenv("JWT_SECRET")
    if not secret:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="JWT verification is not configured",
        )
    try:
        claims = jwt.decode(
            credentials.credentials,
            secret,
            algorithms=[os.getenv("JWT_ALGORITHM", "HS256")],
        )
    except jwt.PyJWTError as error:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid bearer token",
            headers={"WWW-Authenticate": "Bearer"},
        ) from error
    if claims.get("rol") not in {"admin", "gestor"}:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Required role: gestor",
        )


def format_evento(ev):
    """Convierte una entidad ORM de festival al formato público de la API.

    Args:
        ev: Entidad de festival obtenida desde la base de datos.

    Returns:
        Diccionario con fechas, ubicación, estado e información del festival.
    """
    return {
        "id": str(ev.id),
        "nombre": ev.nombre,
        "descripcion": ev.descripcion,
        "fechaInicio": ev.fecha_inicio,
        "fechaFin": ev.fecha_fin,
        "ubicacion": {
            "nombre": ev.ubicacion_nombre,
            "direccion": ev.ubicacion_direccion,
            "ciudad": ev.ubicacion_ciudad,
            "pais": ev.ubicacion_pais,
            "latitud": ev.ubicacion_latitud,
            "longitud": ev.ubicacion_longitud
        } if ev.ubicacion_ciudad else None,
        "imagenUrl": ev.imagen_url,
        "estado": ev.estado,
        "aforo": ev.aforo
    }

def format_slot(slot):
    """Convierte una actuación ORM al formato JSON de la escaleta.

    Args:
        slot: Entidad de actuación persistida.

    Returns:
        Diccionario con los datos públicos de la actuación.
    """
    return {
        "id": str(slot.id),
        "eventoId": str(slot.evento_id),
        "artistaId": slot.artista_id,
        "nombreArtista": slot.nombre_artista,
        "imagenUrl": slot.imagen_url,
        "fecha": slot.fecha,
        "horaInicio": slot.hora_inicio,
        "horaFin": slot.hora_fin,
        "escenario": slot.escenario,
        "orden": slot.orden
    }

def format_pase(pase):
    """Convierte una entidad ORM de pase al formato público de la API.

    Args:
        pase: Entidad de pase persistida.

    Returns:
        Diccionario con precio, stock, estado y condiciones de venta.
    """
    return {
        "id": str(pase.id),
        "eventoId": str(pase.evento_id),
        "nombre": pase.nombre,
        "descripcion": pase.descripcion,
        "tipo": pase.tipo,
        "precio": pase.precio,
        "moneda": pase.moneda,
        "stock": pase.stock,
        "stockReservado": pase.stock_reservado,
        "serviciosIncluidos": pase.servicios_incluidos or [],
        "estado": pase.estado,
        "fechaInicioVenta": pase.fecha_inicio_venta,
        "fechaFinVenta": pase.fecha_fin_venta
    }

# --- EVENTOS ---
@app.get("/eventos", response_model=schemas.PaginatedEventos)
def listar_eventos(
    nombre: Optional[str] = None,
    ubicacion: Optional[str] = None,
    estado: Optional[str] = None,
    fechaDesde: Optional[datetime] = None,
    fechaHasta: Optional[datetime] = None,
    page: int = Query(1, ge=1),
    limit: int = Query(20, ge=1, le=100),
    db: Session = Depends(get_db)
):
    """Filtra festivales y devuelve resultados con metadatos de paginación.

    Args:
        nombre: Filtro opcional de nombre.
        ubicacion: Filtro opcional de ciudad, país o recinto.
        estado: Estado opcional del festival.
        fechaDesde: Inicio mínimo del periodo de búsqueda.
        fechaHasta: Inicio máximo del periodo de búsqueda.
        page: Número de página, comenzando en uno.
        limit: Número máximo de resultados por página.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Página de festivales y total de resultados coincidentes.
    """
    skip = (page - 1) * limit
    items, total = crud.get_eventos(
        db,
        skip=skip,
        limit=limit,
        nombre=nombre,
        estado=estado,
        ubicacion=ubicacion,
        fecha_desde=fechaDesde,
        fecha_hasta=fechaHasta,
    )
    total_pages = (total + limit - 1) // limit if limit > 0 else 1
    
    return {
        "data": [format_evento(ev) for ev in items],
        "paginacion": {"page": page, "limit": limit, "total": total, "totalPages": total_pages}
    }

@app.post(
    "/eventos",
    status_code=status.HTTP_201_CREATED,
    dependencies=[Depends(require_gestor)],
)
def crear_evento(evento: schemas.EventoCreacion, db: Session = Depends(get_db)):
    """Registra un festival nuevo; requiere rol de administrador o gestor.

    Args:
        evento: Datos validados del festival.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Representación pública del festival creado.
    """
    ev = crud.create_evento(db, evento)
    return format_evento(ev)

@app.get("/eventos/{evento_id}")
def obtener_detalle_evento(evento_id: int, db: Session = Depends(get_db)):
    """Devuelve festival, escaleta, pases y lista de artistas vinculados.

    Args:
        evento_id: Identificador del festival solicitado.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Diccionario con los datos ampliados del festival.

    Raises:
        HTTPException: Si el festival no existe.
    """
    ev = crud.get_evento(db, evento_id)
    if not ev:
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    res = format_evento(ev)
    res["escaleta"] = [format_slot(s) for s in ev.escaleta]
    res["pases"] = [format_pase(p) for p in ev.pases]
    res["artistas"] = []
    return res

@app.put("/eventos/{evento_id}", dependencies=[Depends(require_gestor)])
def actualizar_evento(evento_id: int, evento_data: schemas.EventoEdicion, db: Session = Depends(get_db)):
    """Actualiza los campos indicados de un festival existente.

    Args:
        evento_id: Identificador del festival que se modifica.
        evento_data: Campos editables recibidos.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Festival actualizado en formato público.

    Raises:
        HTTPException: Si no existe el festival.
    """
    ev = crud.update_evento(db, evento_id, evento_data)
    if not ev:
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    return format_evento(ev)

@app.delete(
    "/eventos/{evento_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    dependencies=[Depends(require_gestor)],
)
def eliminar_evento(evento_id: int, db: Session = Depends(get_db)):
    """Elimina un festival; requiere rol de administrador o gestor.

    Args:
        evento_id: Identificador del festival que se elimina.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Raises:
        HTTPException: Si el festival no existe.
    """
    ev = crud.delete_evento(db, evento_id)
    if not ev:
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    return

@app.patch("/eventos/{evento_id}/estado", dependencies=[Depends(require_gestor)])
def cambiar_estado_evento(evento_id: int, body: dict, db: Session = Depends(get_db)):
    """Valida y actualiza el estado de un festival.

    Args:
        evento_id: Identificador del festival que se actualiza.
        body: JSON con la clave `estado`.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Festival con el nuevo estado.

    Raises:
        HTTPException: Si el estado no está permitido o no existe el festival.
    """
    nuevo_estado = body.get("estado")
    if nuevo_estado not in ["borrador", "publicado", "cancelado", "finalizado"]:
        raise HTTPException(status_code=400, detail="Estado inválido")
    ev = crud.update_evento(db, evento_id, schemas.EventoEdicion(estado=nuevo_estado))
    if not ev:
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    return format_evento(ev)

# --- ESCALETA ---
@app.get("/eventos/{evento_id}/escaleta")
def listar_escaleta(evento_id: int, db: Session = Depends(get_db)):
    """Lista las actuaciones de un festival existente.

    Args:
        evento_id: Identificador del festival.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Actuaciones agrupadas bajo la clave `data`.

    Raises:
        HTTPException: Si el festival no existe.
    """
    if not crud.get_evento(db, evento_id):
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    return {"data": [format_slot(s) for s in crud.get_slots(db, evento_id)]}

@app.post(
    "/eventos/{evento_id}/escaleta",
    status_code=status.HTTP_201_CREATED,
    dependencies=[Depends(require_gestor)],
)
def crear_slot(evento_id: int, slot: schemas.SlotCreacion, db: Session = Depends(get_db)):
    """Añade una actuación a la escaleta de un festival.

    Args:
        evento_id: Identificador del festival propietario.
        slot: Datos validados de la actuación.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Actuación creada en formato público.

    Raises:
        HTTPException: Si el festival no existe.
    """
    if not crud.get_evento(db, evento_id):
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    return format_slot(crud.create_slot(db, evento_id, slot))

@app.put(
    "/eventos/{evento_id}/escaleta/{slot_id}",
    dependencies=[Depends(require_gestor)],
)
def actualizar_slot(evento_id: int, slot_id: int, slot_data: schemas.SlotEdicion, db: Session = Depends(get_db)):
    """Actualiza una actuación de la escaleta.

    Args:
        evento_id: Identificador del festival de la ruta.
        slot_id: Identificador de la actuación.
        slot_data: Campos editables de la actuación.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Actuación actualizada en formato público.

    Raises:
        HTTPException: Si la actuación no existe.
    """
    s = crud.update_slot(db, slot_id, slot_data)
    if not s:
        raise HTTPException(status_code=404, detail="Slot no encontrado")
    return format_slot(s)

@app.delete(
    "/eventos/{evento_id}/escaleta/{slot_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    dependencies=[Depends(require_gestor)],
)
def eliminar_slot(evento_id: int, slot_id: int, db: Session = Depends(get_db)):
    """Elimina una actuación de una escaleta.

    Args:
        evento_id: Identificador del festival de la ruta.
        slot_id: Identificador de la actuación que se elimina.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Raises:
        HTTPException: Si la actuación no existe.
    """
    s = crud.delete_slot(db, slot_id)
    if not s:
        raise HTTPException(status_code=404, detail="Slot no encontrado")
    return

# --- PASES ---
@app.get("/eventos/{evento_id}/pases")
def listar_pases(evento_id: int, incluirAgotados: bool = False, db: Session = Depends(get_db)):
    """Lista los pases de un festival, ocultando agotados por defecto.

    Args:
        evento_id: Identificador del festival.
        incluirAgotados: Si es verdadero, incluye pases no disponibles.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Pases filtrados bajo la clave `data`.

    Raises:
        HTTPException: Si el festival no existe.
    """
    if not crud.get_evento(db, evento_id):
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    pases = crud.get_pases(db, evento_id)
    if not incluirAgotados:
        pases = [p for p in pases if p.estado == "disponible"]
    return {"data": [format_pase(p) for p in pases]}

@app.post(
    "/eventos/{evento_id}/pases",
    status_code=status.HTTP_201_CREATED,
    dependencies=[Depends(require_gestor)],
)
def crear_pase(evento_id: int, pase: schemas.PaseCreacion, db: Session = Depends(get_db)):
    """Crea un pase para un festival existente.

    Args:
        evento_id: Identificador del festival propietario.
        pase: Datos validados del pase nuevo.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Pase creado en formato público.

    Raises:
        HTTPException: Si el festival no existe.
    """
    if not crud.get_evento(db, evento_id):
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    return format_pase(crud.create_pase(db, evento_id, pase))

@app.get("/eventos/{evento_id}/pases/{pase_id}")
def obtener_pase(evento_id: int, pase_id: int, db: Session = Depends(get_db)):
    """Devuelve un pase solo si pertenece al festival indicado.

    Args:
        evento_id: Identificador del festival propietario.
        pase_id: Identificador del pase solicitado.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Pase solicitado en formato público.

    Raises:
        HTTPException: Si el pase no existe o pertenece a otro festival.
    """
    p = crud.get_pase(db, pase_id)
    if not p or p.evento_id != evento_id:
        raise HTTPException(status_code=404, detail="Pase no encontrado")
    return format_pase(p)

@app.put(
    "/eventos/{evento_id}/pases/{pase_id}",
    dependencies=[Depends(require_gestor)],
)
def actualizar_pase(evento_id: int, pase_id: int, pase_data: schemas.PaseEdicion, db: Session = Depends(get_db)):
    """Actualiza un pase perteneciente al festival indicado.

    Args:
        evento_id: Identificador del festival propietario.
        pase_id: Identificador del pase que se modifica.
        pase_data: Campos editables del pase.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Pase actualizado en formato público.

    Raises:
        HTTPException: Si el pase no existe o pertenece a otro festival.
    """
    p = crud.get_pase(db, pase_id)
    if not p or p.evento_id != evento_id:
        raise HTTPException(status_code=404, detail="Pase no encontrado")
    return format_pase(crud.update_pase(db, pase_id, pase_data))

@app.delete(
    "/eventos/{evento_id}/pases/{pase_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    dependencies=[Depends(require_gestor)],
)
def eliminar_pase(evento_id: int, pase_id: int, db: Session = Depends(get_db)):
    """Elimina un pase perteneciente al festival indicado.

    Args:
        evento_id: Identificador del festival propietario.
        pase_id: Identificador del pase que se elimina.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Raises:
        HTTPException: Si el pase no existe o pertenece a otro festival.
    """
    p = crud.get_pase(db, pase_id)
    if not p or p.evento_id != evento_id:
        raise HTTPException(status_code=404, detail="Pase no encontrado")
    crud.delete_pase(db, pase_id)
    return

# --- USO INTERNO ---
@app.get("/eventos/{evento_id}/pases/{pase_id}/disponibilidad")
def consultar_disponibilidad(evento_id: int, pase_id: int, cantidad: int = 1, db: Session = Depends(get_db)):
    """Comprueba existencia y stock sin modificar la reserva.

    Args:
        evento_id: Identificador del festival.
        pase_id: Identificador del pase cuya disponibilidad se comprueba.
        cantidad: Unidades que se quieren adquirir.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Indicadores de existencia, disponibilidad y stock actual.
    """
    ev = crud.get_evento(db, evento_id)
    p = crud.get_pase(db, pase_id)
    existe_evento = ev is not None
    existe_pase = p is not None and p.evento_id == evento_id
    
    disponible = existe_pase and p.stock >= cantidad and p.estado == "disponible"
    return {
        "eventoId": str(evento_id),
        "paseId": str(pase_id),
        "existeEvento": existe_evento,
        "existePase": existe_pase,
        "disponible": disponible,
        "stockActual": p.stock if p else 0,
        "cantidadSolicitada": cantidad
    }

@app.patch("/eventos/{evento_id}/pases/{pase_id}/stock")
def ajustar_stock(evento_id: int, pase_id: int, ajuste: schemas.AjusteStock, db: Session = Depends(get_db)):
    """Incrementa, decrementa o establece el stock de un pase.

    Args:
        evento_id: Identificador del festival propietario.
        pase_id: Identificador del pase que se actualiza.
        ajuste: Operación y cantidad solicitadas.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Stock anterior, stock resultante y operación realizada.

    Raises:
        HTTPException: Si el pase no existe, falta stock o la operación es inválida.
    """
    p = crud.get_pase(db, pase_id)
    if not p or p.evento_id != evento_id:
        raise HTTPException(status_code=404, detail="Pase no encontrado")
    
    stock_anterior = p.stock
    if ajuste.operacion == "decrementar":
        if stock_anterior < ajuste.cantidad:
            raise HTTPException(status_code=409, detail="Stock insuficiente")
        p.stock -= ajuste.cantidad
    elif ajuste.operacion == "incrementar":
        p.stock += ajuste.cantidad
    elif ajuste.operacion == "establecer":
        p.stock = ajuste.cantidad
    else:
        raise HTTPException(status_code=400, detail="Operación inválida")

    p.estado = "agotado" if p.stock == 0 else "disponible"
    db.commit()
    db.refresh(p)

    return {
        "eventoId": str(evento_id),
        "paseId": str(pase_id),
        "stockAnterior": stock_anterior,
        "stockActual": p.stock,
        "operacion": ajuste.operacion,
        "cantidad": ajuste.cantidad
    }

@app.get("/eventos/{evento_id}/artistas-ids")
def obtener_artistas_ids(evento_id: int, db: Session = Depends(get_db)):
    """Devuelve los identificadores únicos de artistas programados.

    Args:
        evento_id: Identificador del festival consultado.
        db: Sesión SQLAlchemy inyectada por FastAPI.

    Returns:
        Identificador del festival y lista de artistas vinculados.

    Raises:
        HTTPException: Si el festival no existe.
    """
    if not crud.get_evento(db, evento_id):
        raise HTTPException(status_code=404, detail="Evento no encontrado")
    slots = crud.get_slots(db, evento_id)
    return {
        "eventoId": str(evento_id),
        "artistaIds": list(set([s.artista_id for s in slots if s.artista_id]))
    }