package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Modelo de datos del formulario AdminArtista.
 */
public class AdminArtistaForm {

    @NotBlank
    @Size(min = 2, max = 120)
    private String nombre;

    @NotBlank
    @Size(min = 10, max = 10000)
    private String biografia;

    @Size(max = 1000)
    @Pattern(regexp = "^$|^https?://.+$")
    private String imagen;

    /**
     * Devuelve el valor de nombre.
     *
     * @return valor correspondiente a nombre.
     */
    public String getNombre() { return nombre; }
    /**
     * Establece el valor de nombre.
     *
     * @param nombre Nombre visible de la cuenta, producto o recurso.
     */
    public void setNombre(String nombre) { this.nombre = nombre; }
    /**
     * Devuelve el valor de biografia.
     *
     * @return valor correspondiente a biografia.
     */
    public String getBiografia() { return biografia; }
    /**
     * Establece el valor de biografia.
     *
     * @param biografia Texto biogr?fico asociado al artista.
     */
    public void setBiografia(String biografia) { this.biografia = biografia; }
    /**
     * Devuelve el valor de imagen.
     *
     * @return valor correspondiente a imagen.
     */
    public String getImagen() { return imagen; }
    /**
     * Establece el valor de imagen.
     *
     * @param imagen Ruta o URL de la imagen asociada al contenido.
     */
    public void setImagen(String imagen) { this.imagen = imagen; }
}
