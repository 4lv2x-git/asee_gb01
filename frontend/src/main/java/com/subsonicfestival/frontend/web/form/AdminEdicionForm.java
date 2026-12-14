package com.subsonicfestival.frontend.web.form;

import com.subsonicfestival.frontend.web.dto.Usuario;
import jakarta.validation.constraints.NotBlank;

/**
 * Datos que un administrador puede editar de otro usuario.
 */
public class AdminEdicionForm {

    @NotBlank(message = "El nombre es obligatorio.")
    private String nombre;

    private String direccion;

    private String tipoServicio;

    private String descripcionServicio;

    /**
     * Ejecuta la operación de administración edicion solicitada.
     *
     * @param usuario Usuario cuya identidad o informaci?n se consulta en esta operaci?n.
     *
     * @return resultado de la operación de administración edicion.
     */
    public static AdminEdicionForm desde(Usuario usuario) {
        AdminEdicionForm formulario = new AdminEdicionForm();
        if (usuario != null) {
            formulario.setNombre(usuario.nombre());
            formulario.setDireccion(usuario.direccion());
            formulario.setTipoServicio(usuario.tipoServicio());
            formulario.setDescripcionServicio(usuario.descripcionServicio());
        }
        return formulario;
    }

    /**
     * Devuelve el valor de nombre.
     *
     * @return valor correspondiente a nombre.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el valor de nombre.
     *
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve el valor de dirección.
     *
     * @return valor correspondiente a dirección.
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Establece el valor de dirección.
     *
     * @param direccion Direcci?n postal asociada al perfil de usuario.
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * Devuelve el valor de tipo servicio.
     *
     * @return valor correspondiente a tipo servicio.
     */
    public String getTipoServicio() {
        return tipoServicio;
    }

    /**
     * Establece el valor de tipo servicio.
     *
     * @param tipoServicio Categor?a del servicio que ofrece el proveedor.
     */
    public void setTipoServicio(String tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    /**
     * Devuelve el valor de descripción servicio.
     *
     * @return valor correspondiente a descripción servicio.
     */
    public String getDescripcionServicio() {
        return descripcionServicio;
    }

    /**
     * Establece el valor de descripción servicio.
     *
     * @param descripcionServicio Descripci?n del servicio que ofrece el proveedor.
     */
    public void setDescripcionServicio(String descripcionServicio) {
        this.descripcionServicio = descripcionServicio;
    }
}
