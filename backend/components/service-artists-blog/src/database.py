from pymongo import MongoClient
from pymongo.database import Database

from src.config import Settings


def connect(settings: Settings) -> MongoClient:
    """Crea un cliente MongoDB con zona horaria consciente y espera acotada.

    Args:
        settings: Configuración con la URI del servidor MongoDB.

    Returns:
        Cliente MongoDB reutilizable durante el ciclo de vida de la aplicación.
    """
    return MongoClient(
        settings.mongodb_url,
        serverSelectionTimeoutMS=3000,
        tz_aware=True,
    )


def get_database(client: MongoClient, settings: Settings) -> Database:
    """Selecciona la base de datos configurada dentro del cliente.

    Args:
        client: Cliente MongoDB ya conectado o inicializado.
        settings: Configuración que indica el nombre de la base de datos.

    Returns:
        Base de datos MongoDB asociada al servicio.
    """
    return client[settings.mongodb_database]
