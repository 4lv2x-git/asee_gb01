"""Pruebas de integración de la API de festivales y sus pases."""

import gc
import os
from pathlib import Path
from datetime import datetime, timedelta, timezone

os.environ["DATABASE_URL"] = "sqlite:///./test-festivals.db"
os.environ["JWT_SECRET"] = "test-secret-key-with-at-least-32-bytes"

import jwt
from fastapi.testclient import TestClient

from src.main import app
from src.database import engine


client = TestClient(app)


def auth_headers(role):
    """Genera cabeceras Bearer de prueba para el rol solicitado.

    Args:
        role: Rol que se codifica en el token JWT.

    Returns:
        Cabecera `Authorization` con un token firmado para las pruebas.
    """
    token = jwt.encode(
        {
            "sub": f"test-{role}",
            "rol": role,
            "exp": datetime.now(timezone.utc) + timedelta(minutes=5),
        },
        os.environ["JWT_SECRET"],
        algorithm="HS256",
    )
    return {"Authorization": f"Bearer {token}"}


def test_event_crud_and_pass_availability():
    """Verifica creación, listado y consulta de disponibilidad de pases."""
    created = client.post(
        "/eventos",
        json={
            "nombre": "Prueba Festival",
            "descripcion": "Festival usado por las pruebas",
            "fechaInicio": "2027-07-16T16:00:00",
            "fechaFin": "2027-07-18T23:30:00",
            "ubicacion": {
                "ciudad": "Madrid",
                "pais": "España",
                "latitud": 40.4168,
                "longitud": -3.7038,
            },
            "imagenUrl": "/images/riverland.png",
            "estado": "publicado",
            "aforo": 1000,
        },
        headers=auth_headers("gestor"),
    )
    assert created.status_code == 201
    event = created.json()

    listed = client.get("/eventos", params={"nombre": "Prueba", "estado": "publicado"})
    assert listed.status_code == 200
    assert listed.json()["paginacion"]["total"] >= 1

    pase = client.post(
        f"/eventos/{event['id']}/pases",
        json={
            "nombre": "General",
            "precio": 60,
            "stock": 1000,
            "tipo": "abono",
            "estado": "disponible",
            "serviciosIncluidos": ["Escenarios", "Food & craft"],
        },
        headers=auth_headers("admin"),
    )
    assert pase.status_code == 201

    disponibilidad = client.get(
        f"/eventos/{event['id']}/pases/{pase.json()['id']}/disponibilidad",
        params={"cantidad": 2},
    )
    assert disponibilidad.status_code == 200
    assert disponibilidad.json()["disponible"] is True


def test_festival_management_requires_gestor_token():
    """Confirma que las rutas de gestión rechazan visitantes y proveedores."""
    payload = {
        "nombre": "No autorizado",
        "fechaInicio": "2027-07-16T16:00:00",
        "fechaFin": "2027-07-18T23:30:00",
        "estado": "borrador",
    }

    assert client.post("/eventos", json=payload).status_code == 401
    assert client.post(
        "/eventos", json=payload, headers=auth_headers("proveedor")
    ).status_code == 403


def teardown_module():
    """Libera el motor SQLAlchemy y elimina la base de datos temporal."""
    engine.dispose()
    gc.collect()
    Path("test-festivals.db").unlink(missing_ok=True)
