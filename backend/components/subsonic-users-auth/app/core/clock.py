"""Utilidad de tiempo común para generar fechas UTC con zona horaria."""

from datetime import datetime, timezone


def utc_now() -> datetime:
    """Devuelve la hora actual como fecha consciente en UTC."""
    return datetime.now(timezone.utc)
