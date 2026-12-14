from fastapi import APIRouter

router = APIRouter(tags=["Health"])


@router.get("/health")
async def health() -> dict[str, str]:
    """Devuelve una señal básica de disponibilidad del proceso HTTP.

    Returns:
        Estado textual del servicio.
    """
    return {"status": "ok"}
