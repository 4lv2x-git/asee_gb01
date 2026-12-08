package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Formulario de registro de clientes y proveedores.
 */
public class RegistroForm {

    @NotBlank(message = "Introduce tu nombre.")
    private String nombre;

    @NotBlank(message = "Introduce tu correo electrónico.")
    @Email(message = "Introduce un correo electrónico válido.")
    private String correo;

    @NotBlank(message = "Introduce una contraseña.")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres.")
    private String password;

    @NotBlank(message = "Repite la contraseña.")
    private String passwordConfirm;

    @Pattern(regexp = "cliente|proveedor", message = "Selecciona un tipo de cuenta válido.")
    private String rol = "cliente";

    @Size(max = 200, message = "El nombre de la empresa no puede superar los 200 caracteres.")
    private String empresa;

    private String tipoServicio;

    private String descripcionServicio;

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
     * Devuelve el valor de correo electrónico.
     *
     * @return valor correspondiente a correo electrónico.
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Establece el valor de correo electrónico.
     *
     * @param correo Direcci?n de correo electr?nico asociada a la cuenta.
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Devuelve el valor de contraseña.
     *
     * @return valor correspondiente a contraseña.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Establece el valor de contraseña.
     *
     * @param password Contrase?a actual o nueva que se valida en la solicitud.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Devuelve el valor de contraseña confirm.
     *
     * @return valor correspondiente a contraseña confirm.
     */
    public String getPasswordConfirm() {
        return passwordConfirm;
    }

    /**
     * Establece el valor de contraseña confirm.
     *
     * @param passwordConfirm Repetici?n de la contrase?a para comprobar que coincide.
     */
    public void setPasswordConfirm(String passwordConfirm) {
        this.passwordConfirm = passwordConfirm;
    }

    /**
     * Devuelve el valor de rol.
     *
     * @return valor correspondiente a rol.
     */
    public String getRol() {
        return rol;
    }

    /**
     * Establece el valor de rol.
     *
     * @param rol Rol de acceso que se verifica o asigna al usuario.
     */
    public void setRol(String rol) {
        this.rol = rol;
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
