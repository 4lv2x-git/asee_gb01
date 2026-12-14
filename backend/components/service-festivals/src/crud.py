"""Operaciones de persistencia SQLAlchemy para festivales y sus recursos."""

from sqlalchemy.orm import Session
from . import models, schemas

# --- EVENTOS ---
def get_evento(db: Session, evento_id: int):
    """Busca un festival por su clave primaria.

    Args:
        db: Sesión SQLAlchemy activa.
        evento_id: Identificador numérico del festival.

    Returns:
        Festival encontrado o `None`.
    """
    return db.query(models.EventoModel).filter(models.EventoModel.id == evento_id).first()

def get_eventos(
    db: Session,
    skip: int = 0,
    limit: int = 20,
    nombre: str = None,
    ubicacion: str = None,
    estado: str = None,
    fecha_desde=None,
    fecha_hasta=None,
):
    """Filtra festivales y devuelve la página solicitada junto al total.

    Args:
        db: Sesión SQLAlchemy activa.
        skip: Cantidad de filas que se omiten.
        limit: Número máximo de festivales devueltos.
        nombre: Filtro parcial opcional por nombre.
        ubicacion: Filtro parcial por nombre de recinto, ciudad o país.
        estado: Estado que deben tener los festivales.
        fecha_desde: Fecha mínima de inicio incluida en la búsqueda.
        fecha_hasta: Fecha máxima de inicio incluida en la búsqueda.

    Returns:
        Tupla con los festivales de la página y el total de coincidencias.
    """
    query = db.query(models.EventoModel)
    if nombre:
        query = query.filter(models.EventoModel.nombre.ilike(f"%{nombre}%"))
    if estado:
        query = query.filter(models.EventoModel.estado == estado)
    if ubicacion:
        query = query.filter(
            (models.EventoModel.ubicacion_ciudad.ilike(f"%{ubicacion}%"))
            | (models.EventoModel.ubicacion_pais.ilike(f"%{ubicacion}%"))
            | (models.EventoModel.ubicacion_nombre.ilike(f"%{ubicacion}%"))
        )
    if fecha_desde:
        query = query.filter(models.EventoModel.fecha_inicio >= fecha_desde)
    if fecha_hasta:
        query = query.filter(models.EventoModel.fecha_inicio <= fecha_hasta)
    total = query.count()
    items = query.offset(skip).limit(limit).all()
    return items, total

def create_evento(db: Session, evento: schemas.EventoCreacion):
    """Persiste un festival junto con los datos de ubicación recibidos.

    Args:
        db: Sesión SQLAlchemy activa.
        evento: Datos validados para crear el festival.

    Returns:
        Entidad persistida y recargada desde la base de datos.
    """
    ubicacion = evento.ubicacion or schemas.UbicacionSchema()
    db_evento = models.EventoModel(
        nombre=evento.nombre,
        descripcion=evento.descripcion,
        fecha_inicio=evento.fechaInicio,
        fecha_fin=evento.fechaFin,
        ubicacion_nombre=ubicacion.nombre,
        ubicacion_direccion=ubicacion.direccion,
        ubicacion_ciudad=ubicacion.ciudad,
        ubicacion_pais=ubicacion.pais,
        ubicacion_latitud=ubicacion.latitud,
        ubicacion_longitud=ubicacion.longitud,
        imagen_url=evento.imagenUrl,
        estado=evento.estado or "borrador",
        aforo=evento.aforo
    )
    db.add(db_evento)
    db.commit()
    db.refresh(db_evento)
    return db_evento

def update_evento(db: Session, evento_id: int, evento_data: schemas.EventoEdicion):
    """Actualiza únicamente los campos presentes en la solicitud.

    Args:
        db: Sesión SQLAlchemy activa.
        evento_id: Identificador del festival que se modifica.
        evento_data: Campos opcionales que se deben actualizar.

    Returns:
        Festival actualizado o `None` si no existe.
    """
    db_evento = get_evento(db, evento_id)
    if not db_evento:
        return None
    update_data = evento_data.model_dump(exclude_unset=True)
    if "nombre" in update_data: db_evento.nombre = update_data["nombre"]
    if "descripcion" in update_data: db_evento.descripcion = update_data["descripcion"]
    if "fechaInicio" in update_data: db_evento.fecha_inicio = update_data["fechaInicio"]
    if "fechaFin" in update_data: db_evento.fecha_fin = update_data["fechaFin"]
    if "imagenUrl" in update_data: db_evento.imagen_url = update_data["imagenUrl"]
    if "estado" in update_data: db_evento.estado = update_data["estado"]
    if "aforo" in update_data: db_evento.aforo = update_data["aforo"]
    if evento_data.ubicacion:
        u = evento_data.ubicacion
        if u.nombre is not None: db_evento.ubicacion_nombre = u.nombre
        if u.direccion is not None: db_evento.ubicacion_direccion = u.direccion
        if u.ciudad is not None: db_evento.ubicacion_ciudad = u.ciudad
        if u.pais is not None: db_evento.ubicacion_pais = u.pais
        if u.latitud is not None: db_evento.ubicacion_latitud = u.latitud
        if u.longitud is not None: db_evento.ubicacion_longitud = u.longitud

    db.commit()
    db.refresh(db_evento)
    return db_evento

def delete_evento(db: Session, evento_id: int):
    """Elimina un festival existente y sus relaciones en cascada.

    Args:
        db: Sesión SQLAlchemy activa.
        evento_id: Identificador del festival que se elimina.

    Returns:
        Festival eliminado o `None` si no existía.
    """
    db_evento = get_evento(db, evento_id)
    if db_evento:
        db.delete(db_evento)
        db.commit()
    return db_evento

# --- ESCALETA (SLOTS) ---
def get_slots(db: Session, evento_id: int):
    """Lista las actuaciones asociadas a un festival.

    Args:
        db: Sesión SQLAlchemy activa.
        evento_id: Identificador del festival.

    Returns:
        Actuaciones asociadas, o una lista vacía si no hay ninguna.
    """
    return db.query(models.SlotModel).filter(models.SlotModel.evento_id == evento_id).all()

def create_slot(db: Session, evento_id: int, slot: schemas.SlotCreacion):
    """Crea y persiste una actuación dentro de la escaleta.

    Args:
        db: Sesión SQLAlchemy activa.
        evento_id: Festival al que se vincula la actuación.
        slot: Datos validados de la actuación.

    Returns:
        Actuación persistida y recargada.
    """
    db_slot = models.SlotModel(
        evento_id=evento_id,
        artista_id=slot.artistaId,
        nombre_artista=slot.nombreArtista,
        imagen_url=slot.imagenUrl,
        fecha=slot.fecha,
        hora_inicio=slot.horaInicio,
        hora_fin=slot.horaFin,
        escenario=slot.escenario,
        orden=slot.orden or 0
    )
    db.add(db_slot)
    db.commit()
    db.refresh(db_slot)
    return db_slot

def update_slot(db: Session, slot_id: int, slot_data: schemas.SlotEdicion):
    """Actualiza los campos proporcionados de una actuación.

    Args:
        db: Sesión SQLAlchemy activa.
        slot_id: Identificador de la actuación.
        slot_data: Campos opcionales que se deben modificar.

    Returns:
        Actuación actualizada o `None` si no existe.
    """
    db_slot = db.query(models.SlotModel).filter(models.SlotModel.id == slot_id).first()
    if not db_slot:
        return None
    update_data = slot_data.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        db_key = "artista_id" if key == "artistaId" else ("nombre_artista" if key == "nombreArtista" else ("imagen_url" if key == "imagenUrl" else ("hora_inicio" if key == "horaInicio" else ("hora_fin" if key == "horaFin" else key))))
        setattr(db_slot, db_key, value)
    db.commit()
    db.refresh(db_slot)
    return db_slot

def delete_slot(db: Session, slot_id: int):
    """Elimina una actuación de la escaleta.

    Args:
        db: Sesión SQLAlchemy activa.
        slot_id: Identificador de la actuación que se elimina.

    Returns:
        Actuación eliminada o `None` si no existía.
    """
    db_slot = db.query(models.SlotModel).filter(models.SlotModel.id == slot_id).first()
    if db_slot:
        db.delete(db_slot)
        db.commit()
    return db_slot

# --- PASES ---
def get_pases(db: Session, evento_id: int):
    """Lista los pases que pertenecen a un festival.

    Args:
        db: Sesión SQLAlchemy activa.
        evento_id: Identificador del festival propietario.

    Returns:
        Pases asociados al festival.
    """
    return db.query(models.PaseModel).filter(models.PaseModel.evento_id == evento_id).all()

def get_pase(db: Session, pase_id: int):
    """Busca un pase por su clave primaria.

    Args:
        db: Sesión SQLAlchemy activa.
        pase_id: Identificador numérico del pase.

    Returns:
        Pase encontrado o `None`.
    """
    return db.query(models.PaseModel).filter(models.PaseModel.id == pase_id).first()

def create_pase(db: Session, evento_id: int, pase: schemas.PaseCreacion):
    """Crea un pase asociado al festival indicado.

    Args:
        db: Sesión SQLAlchemy activa.
        evento_id: Identificador del festival al que pertenece el pase.
        pase: Datos validados del nuevo pase.

    Returns:
        Pase persistido y recargado desde la base de datos.
    """
    db_pase = models.PaseModel(
        evento_id=evento_id,
        nombre=pase.nombre,
        descripcion=pase.descripcion,
        tipo=pase.tipo or "general",
        precio=pase.precio,
        moneda=pase.moneda or "EUR",
        stock=pase.stock,
        servicios_incluidos=pase.serviciosIncluidos,
        estado=pase.estado or "disponible",
        fecha_inicio_venta=pase.fechaInicioVenta,
        fecha_fin_venta=pase.fechaFinVenta
    )
    db.add(db_pase)
    db.commit()
    db.refresh(db_pase)
    return db_pase

def update_pase(db: Session, pase_id: int, pase_data: schemas.PaseEdicion):
    """Actualiza los campos presentes de un pase existente.

    Args:
        db: Sesión SQLAlchemy activa.
        pase_id: Identificador del pase que se modifica.
        pase_data: Campos opcionales que se deben actualizar.

    Returns:
        Pase actualizado o `None` si no existe.
    """
    db_pase = get_pase(db, pase_id)
    if not db_pase:
        return None
    update_data = pase_data.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        db_key = "stock_reservado" if key == "stockReservado" else ("servicios_incluidos" if key == "serviciosIncluidos" else ("fecha_inicio_venta" if key == "fechaInicioVenta" else ("fecha_fin_venta" if key == "fechaFinVenta" else key)))
        setattr(db_pase, db_key, value)
    db.commit()
    db.refresh(db_pase)
    return db_pase

def delete_pase(db: Session, pase_id: int):
    """Elimina un pase de la base de datos.

    Args:
        db: Sesión SQLAlchemy activa.
        pase_id: Identificador del pase que se elimina.

    Returns:
        Pase eliminado o `None` si no existía.
    """
    db_pase = get_pase(db, pase_id)
    if db_pase:
        db.delete(db_pase)
        db.commit()
    return db_pase