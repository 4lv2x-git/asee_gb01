package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Formulario de inicio de sesion.
 */
public class LoginForm {

    @NotBlank(message = "Introduce tu correo electrónico.")
    @Email(message = "Introduce un correo electrónico válido.")
    private String correo;

    @NotBlank(message = "Introduce tu contraseña.")
    private String password;

    private String next;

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
     * Devuelve el valor de next.
     *
     * @return valor correspondiente a next.
     */
    public String getNext() {
        return next;
    }

    /**
     * Establece el valor de next.
     *
     * @param next Ruta local solicitada para continuar despu?s de iniciar sesi?n.
     */
    public void setNext(String next) {
        this.next = next;
    }
}
