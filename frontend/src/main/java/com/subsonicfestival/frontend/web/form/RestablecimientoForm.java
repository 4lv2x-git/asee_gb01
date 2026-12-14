package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulario para establecer una nueva contrasena con un codigo de recuperacion.
 */
public class RestablecimientoForm {

    @NotBlank(message = "Introduce el código de recuperación.")
    @Size(min = 16, message = "El código no es válido.")
    private String codigo;

    @NotBlank(message = "Introduce una contraseña.")
    @Size(min = 8, message = "La nueva contraseña debe tener al menos 8 caracteres.")
    private String nuevaPassword;

    @NotBlank(message = "Repite la nueva contraseña.")
    private String nuevaPasswordConfirm;

    /**
     * Devuelve el valor de código.
     *
     * @return valor correspondiente a código.
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Establece el valor de código.
     *
     * @param codigo C?digo de verificaci?n o de resultado asociado a la operaci?n.
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Devuelve el valor de nueva contraseña.
     *
     * @return valor correspondiente a nueva contraseña.
     */
    public String getNuevaPassword() {
        return nuevaPassword;
    }

    /**
     * Establece el valor de nueva contraseña.
     *
     * @param nuevaPassword Contrase?a que se guardar? tras validar la recuperaci?n.
     */
    public void setNuevaPassword(String nuevaPassword) {
        this.nuevaPassword = nuevaPassword;
    }

    /**
     * Devuelve el valor de nueva contraseña confirm.
     *
     * @return valor correspondiente a nueva contraseña confirm.
     */
    public String getNuevaPasswordConfirm() {
        return nuevaPasswordConfirm;
    }

    /**
     * Establece el valor de nueva contraseña confirm.
     *
     * @param nuevaPasswordConfirm Repetici?n de la nueva contrase?a para comprobar que coincide.
     */
    public void setNuevaPasswordConfirm(String nuevaPasswordConfirm) {
        this.nuevaPasswordConfirm = nuevaPasswordConfirm;
    }
}
