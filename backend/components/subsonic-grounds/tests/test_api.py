"""Pruebas de integración HTTP para permisos y ciclo de vida de espacios."""

import gc
import os
from pathlib import Path

os.environ["DATABASE_URL"] = "sqlite:///./test-grounds.db"

from fastapi.testclient import TestClient

from app.main import app
from app.database import engine


client = TestClient(app)


def test_ground_create_list_detail_update_delete(monkeypatch):
    """Comprueba permisos, consulta, alquiler y eliminación de un espacio."""
    payload = {
        "evento_id": "1",
        "tipo": "Comida",
        "dimensiones": "4 x 3 m",
        "ubicacion": "Zona norte",
        "servicios_incluidos": ["Electricidad", "Agua"],
        "precio": 450,
        "estado": "disponible",
    }

    unauthenticated = client.post("/api/grounds", json=payload)
    assert unauthenticated.status_code == 401

    provider_cannot_publish = client.post(
        "/api/grounds",
        json=payload,
        headers={"X-User-Role": "proveedor"},
    )
    assert provider_cannot_publish.status_code == 403

    created = client.post(
        "/api/grounds",
        json=payload,
        headers={"X-User-Role": "gestor"},
    )
    assert created.status_code == 201
    ground = created.json()

    listed = client.get("/api/grounds", params={"tipo": "Comida"})
    assert listed.status_code == 200
    assert any(item["id"] == ground["id"] for item in listed.json())

    detail = client.get(f"/api/grounds/{ground['id']}")
    assert detail.status_code == 200
    assert detail.json()["tipo"] == "Comida"

    rented = client.post(
        f"/api/grounds/{ground['id']}/alquilar",
        json={"proveedor_id": "provider-1"},
        headers={"X-User-Role": "proveedor"},
    )
    assert rented.status_code == 200
    assert rented.json()["estado"] == "reservado"

    monkeypatch.setenv("INTERNAL_API_KEY", "grounds-internal-test-key")
    unauthorized_history = client.get(
        "/v1/interno/proveedores/provider-1/espacios",
    )
    assert unauthorized_history.status_code == 403

    history = client.get(
        "/v1/interno/proveedores/provider-1/espacios",
        headers={"X-Internal-Key": "grounds-internal-test-key"},
    )
    assert history.status_code == 200
    assert [item["id"] for item in history.json()] == [ground["id"]]

    provider_cannot_delete = client.delete(
        f"/api/grounds/{ground['id']}",
        headers={"X-User-Role": "proveedor"},
    )
    assert provider_cannot_delete.status_code == 403

    deleted = client.delete(
        f"/api/grounds/{ground['id']}",
        headers={"X-User-Role": "gestor"},
    )
    assert deleted.status_code == 204


def teardown_module():
    """Libera el motor de prueba y elimina el archivo SQLite temporal."""
    engine.dispose()
    gc.collect()
    Path("test-grounds.db").unlink(missing_ok=True)
