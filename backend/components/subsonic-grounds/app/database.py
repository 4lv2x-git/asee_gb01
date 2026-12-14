"""Configuración del motor SQLAlchemy y sesiones por petición."""

import os
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base

# Usa un archivo local SQLite por defecto (no requiere instalar servidor de base de datos)
DATABASE_URL = os.getenv("DATABASE_URL", "sqlite:///./espacios.db")

# Configuración necesaria únicamente para SQLite en FastAPI
connect_args = {"check_same_thread": False} if DATABASE_URL.startswith("sqlite") else {}

engine = create_engine(DATABASE_URL, connect_args=connect_args)
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
Base = declarative_base()

def get_db():
    """Proporciona una sesión de base de datos y la cierra al finalizar.

    Yields:
        Sesión SQLAlchemy ligada al motor configurado.
    """
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
