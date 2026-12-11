package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.NotBlank;

/**
 * Formulario para verificar el correo con el codigo recibido.
 */
public class VerificacionForm {

    @NotBlank(message = "Introduce el código recibido.")
    private String codigo;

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
}
