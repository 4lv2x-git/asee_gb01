package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulario con el que un administrador restablece la contrasena de un usuario.
 */
public class AdminPasswordForm {

    @NotBlank(message = "Introduce una contraseña.")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres.")
    private String nuevaPassword;

    @NotBlank(message = "Repite la contraseña.")
    private String nuevaPasswordConfirm;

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
