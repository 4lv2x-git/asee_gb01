async def test_health(client):
    """Comprueba que el endpoint de salud responde con estado disponible."""
    response = await client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "ok"}
