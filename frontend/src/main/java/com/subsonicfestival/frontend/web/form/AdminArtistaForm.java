package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getBiografia() { return biografia; }
    public void setBiografia(String biografia) { this.biografia = biografia; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
}
