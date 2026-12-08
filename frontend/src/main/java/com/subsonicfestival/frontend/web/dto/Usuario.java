package com.subsonicfestival.frontend.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Usuario devuelto por el microservicio {@code subsonic-users-auth}.
 *
 * @param id identificador de usuario.
 * @param nombre nombre.
 * @param correo valor de correo asociado al tipo Usuario.
 * @param rol rol de usuario.
 * @param estado estado.
 * @param emailVerificado valor de emailVerificado asociado al tipo Usuario.
 * @param direccion dirección.
 * @param empresa empresa proveedora.
 * @param tipoServicio tipo de servicio.
 * @param descripcionServicio descripción del servicio.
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

    /**
     * Crea una instancia de {@code Usuario} con los valores especificados.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     * @param correo Direcci?n de correo electr?nico asociada a la cuenta.
     * @param rol Rol de acceso que se verifica o asigna al usuario.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param emailVerificado Indica si el correo de la cuenta ya se ha verificado.
     * @param direccion Direcci?n postal asociada al perfil de usuario.
     * @param tipoServicio Categor?a del servicio que ofrece el proveedor.
     * @param descripcionServicio Descripci?n del servicio que ofrece el proveedor.
     */
    public Usuario(String id, String nombre, String correo, String rol, String estado,
                   boolean emailVerificado, String direccion, String tipoServicio,
                   String descripcionServicio) {
        this(id, nombre, correo, rol, estado, emailVerificado, direccion, null,
                tipoServicio, descripcionServicio);
    }

    /**
     * Indica si se cumple la condición de es administración.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    public boolean esAdmin() {
        return "admin".equals(rol) || "gestor".equals(rol);
    }

    /**
     * Indica si se cumple la condición de es gestor.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    public boolean esGestor() {
        return esAdmin();
    }

    /**
     * Indica si se cumple la condición de es proveedor.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    public boolean esProveedor() {
        return "proveedor".equals(rol);
    }

    /**
     * Indica si se cumple la condición de esta activo.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    public boolean estaActivo() {
        return "activo".equals(estado);
    }
}
