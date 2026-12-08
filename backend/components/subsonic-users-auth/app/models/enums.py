from enum import Enum


class Rol(str, Enum):
    """Roles que determinan permisos y tipo de cuenta en la plataforma."""
    CLIENTE = "cliente"
    PROVEEDOR = "proveedor"
    GESTOR = "gestor"
    ADMIN = "admin"
    VISITANTE = "visitante"


class Estado(str, Enum):
    """Estados operativos permitidos para una cuenta de usuario."""
    ACTIVO = "activo"
    SUSPENDIDO = "suspendido"


class TipoCodigo(str, Enum):
    """Usos admitidos para los códigos temporales de verificación."""
    EMAIL_VERIFICATION = "email_verification"
    PASSWORD_RESET = "password_reset"
