package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Formulario para solicitar un codigo de recuperacion.
 */
public class RecuperacionForm {

    @NotBlank(message = "Introduce tu correo electrónico.")
    @Email(message = "Introduce un correo electrónico válido.")
    private String correo;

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
}
