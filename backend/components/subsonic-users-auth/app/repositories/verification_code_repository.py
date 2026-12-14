from datetime import datetime

from app.models.enums import TipoCodigo
from app.models.verification_code import VerificationCode


class VerificationCodeRepository:
    """Persistencia y ciclo de vida de códigos de verificación temporales."""

    async def invalidate_previous(self, user_id: str, tipo: TipoCodigo) -> None:
        """Marca como usados los códigos previos del mismo usuario y tipo.

        Args:
            user_id: Usuario propietario de los códigos.
            tipo: Finalidad del código que se invalida.
        """
        await VerificationCode.find(
            VerificationCode.user_id == user_id,
            VerificationCode.tipo == tipo,
            VerificationCode.used == False,  # noqa: E712
        ).update({"$set": {"used": True}})

    async def create(self, *, user_id: str, tipo: TipoCodigo, code_hash: str, expires_at: datetime) -> VerificationCode:
        """Guarda el hash de un código junto con su tipo y expiración.

        Args:
            user_id: Identificador del usuario destinatario.
            tipo: Finalidad del código, como verificación o recuperación.
            code_hash: Hash del secreto que se enviará al usuario.
            expires_at: Fecha límite de validez del código.

        Returns:
            Documento del código insertado.
        """
        code = VerificationCode(user_id=user_id, tipo=tipo, code_hash=code_hash, expires_at=expires_at)
        return await code.insert()

    async def find_active_by_hash(self, *, tipo: TipoCodigo, code_hash: str, now: datetime) -> VerificationCode | None:
        """Busca un código sin usar y aún vigente para el propósito indicado.

        Args:
            tipo: Finalidad esperada del código.
            code_hash: Hash del código presentado.
            now: Instante actual usado para comprobar la expiración.

        Returns:
            Código activo que coincide o `None`.
        """
        return await VerificationCode.find_one(
            VerificationCode.tipo == tipo,
            VerificationCode.code_hash == code_hash,
            VerificationCode.used == False,  # noqa: E712
            VerificationCode.expires_at > now,
        )

    async def mark_used(self, code: VerificationCode) -> VerificationCode:
        """Marca un código como consumido y persiste el cambio.

        Args:
            code: Código que no debe volver a aceptarse.

        Returns:
            Documento actualizado.
        """
        code.used = True
        await code.save()
        return code
