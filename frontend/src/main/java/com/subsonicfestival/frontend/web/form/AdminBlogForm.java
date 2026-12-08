package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Modelo de datos del formulario AdminBlog.
 */
public class AdminBlogForm {

    @NotBlank
    @Size(min = 3, max = 160)
    private String titulo;

    @NotBlank
    @Size(min = 10, max = 500)
    private String resumen;

    @Size(max = 1000)
    private String imagen;

    @NotBlank
    @Size(min = 20, max = 20000)
    private String contenido;

    /**
     * Devuelve el valor de título.
     *
     * @return valor correspondiente a título.
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Establece el valor de título.
     *
     * @param titulo T?tulo del art?culo o evento.
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Devuelve el valor de resumen.
     *
     * @return valor correspondiente a resumen.
     */
    public String getResumen() {
        return resumen;
    }

    /**
     * Establece el valor de resumen.
     *
     * @param resumen Texto breve que resume el contenido.
     */
    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    /**
     * Devuelve el valor de imagen.
     *
     * @return valor correspondiente a imagen.
     */
    public String getImagen() {
        return imagen;
    }

    /**
     * Establece el valor de imagen.
     *
     * @param imagen Ruta o URL de la imagen asociada al contenido.
     */
    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    /**
     * Devuelve el valor de contenido.
     *
     * @return valor correspondiente a contenido.
     */
    public String getContenido() {
        return contenido;
    }

    /**
     * Establece el valor de contenido.
     *
     * @param contenido Contenido principal del art?culo.
     */
    public void setContenido(String contenido) {
        this.contenido = contenido;
    }
}
