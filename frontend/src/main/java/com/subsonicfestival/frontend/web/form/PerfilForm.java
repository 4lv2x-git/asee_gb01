package com.subsonicfestival.frontend.web.form;

import com.subsonicfestival.frontend.web.dto.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos editables del perfil propio.
 */
public class PerfilForm {

    @NotBlank(message = "El nombre es obligatorio.")
    private String nombre;

    private String direccion;

    @Size(max = 200, message = "El nombre de la empresa no puede superar los 200 caracteres.")
    private String empresa;

    private String tipoServicio;

    private String descripcionServicio;

    /**
     * Ejecuta la operación de perfil solicitada.
     *
     * @param usuario Usuario cuya identidad o informaci?n se consulta en esta operaci?n.
     *
     * @return resultado de la operación de perfil.
     */
    public static PerfilForm desde(Usuario usuario) {
        PerfilForm formulario = new PerfilForm();
        if (usuario != null) {
            formulario.setNombre(usuario.nombre());
            formulario.setDireccion(usuario.direccion());
            formulario.setEmpresa(usuario.empresa());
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
     * Devuelve el valor de empresa.
     *
     * @return valor correspondiente a empresa.
     */
    public String getEmpresa() {
        return empresa;
    }

    /**
     * Establece el valor de empresa.
     *
     * @param empresa Nombre de la empresa del proveedor.
     */
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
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
