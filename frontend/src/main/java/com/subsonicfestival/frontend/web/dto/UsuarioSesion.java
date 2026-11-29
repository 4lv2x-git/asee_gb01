package com.subsonicfestival.frontend.web.dto;

import java.io.Serializable;

/**
 * Copia serializable de {@link Usuario} para almacenarla en la HttpSession.
 * S2441: los atributos de sesion deben ser Serializable para que el contenedor
 * pueda serializar la sesion (reinicio o cluster).
 */
public record UsuarioSesion(
        String id,
        String nombre,
        String correo,
        String rol,
        String estado,
        boolean emailVerificado,
        String direccion,
        String tipoServicio,
        String descripcionServicio) implements Serializable {

    private static final long serialVersionUID = 1L;

    public static UsuarioSesion de(Usuario usuario) {
        return new UsuarioSesion(
                usuario.id(),
                usuario.nombre(),
                usuario.correo(),
                usuario.rol(),
                usuario.estado(),
                usuario.emailVerificado(),
                usuario.direccion(),
                usuario.tipoServicio(),
                usuario.descripcionServicio());
    }

    public Usuario aUsuario() {
        return new Usuario(id, nombre, correo, rol, estado, emailVerificado,
                direccion, tipoServicio, descripcionServicio);
    }
}
