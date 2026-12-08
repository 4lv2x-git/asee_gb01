import httpx

from app.core.config import get_settings
from app.core.exceptions import BadGatewayError


class SpacesClient:
    """Cliente HTTP del servicio de espacios para consultas de proveedores."""

    async def get_espacios_by_proveedor(self, proveedor_id: str) -> list[dict]:
        """Obtiene los espacios relacionados con un proveedor.

        Args:
            proveedor_id: Identificador de la cuenta proveedora.

        Returns:
            Espacios que devuelve el servicio remoto normalizados como lista.

        Raises:
            BadGatewayError: Si el servicio remoto no responde correctamente.
        """
        settings = get_settings()
        url = f"{settings.spaces_service_url}/interno/proveedores/{proveedor_id}/espacios"
        try:
            async with httpx.AsyncClient(timeout=settings.spaces_timeout_seconds) as client:
                response = await client.get(url, headers={"X-Internal-Key": settings.internal_api_key})
            response.raise_for_status()
            data = response.json()
            return data if isinstance(data, list) else [data]
        except httpx.HTTPError as exc:
            raise BadGatewayError("Gestor de espacios no disponible") from exc


class FakeSpacesClient:
    """Doble de prueba que registra la consulta sin realizar llamadas HTTP."""

    def __init__(self):
        """Inicializa el registro de la última consulta recibida."""
        self.called_with: str | None = None

    async def get_espacios_by_proveedor(self, proveedor_id: str) -> list[dict]:
        """Registra el proveedor consultado y devuelve una respuesta vacía.

        Args:
            proveedor_id: Identificador de proveedor usado por la prueba.

        Returns:
            Lista vacía de espacios.
        """
        self.called_with = proveedor_id
        return []
