"""Configuración del formato común de registro de eventos del servicio."""

import logging


def configure_logging() -> None:
    """Activa el nivel INFO y un formato uniforme para los registros."""
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s %(levelname)s %(name)s %(message)s",
    )
