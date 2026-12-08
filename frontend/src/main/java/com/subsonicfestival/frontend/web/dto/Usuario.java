package com.subsonicfestival.frontend.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Usuario devuelto por el microservicio {@code subsonic-users-auth}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Usuario(
        String id,
        String nombre,
        String correo,
        String rol,
        String estado,
        boolean emailVerificado,
        String direccion,
        String empresa,
        String tipoServicio,
        String descripcionServicio) {

    public Usuario(String id, String nombre, String correo, String rol, String estado,
                   boolean emailVerificado, String direccion, String tipoServicio,
                   String descripcionServicio) {
        this(id, nombre, correo, rol, estado, emailVerificado, direccion, null,
                tipoServicio, descripcionServicio);
    }

    public boolean esAdmin() {
        return "admin".equals(rol) || "gestor".equals(rol);
    }

    public boolean esGestor() {
        return esAdmin();
    }

    public boolean esProveedor() {
        return "proveedor".equals(rol);
    }

    public boolean estaActivo() {
        return "activo".equals(estado);
    }
}
