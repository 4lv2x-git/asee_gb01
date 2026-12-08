package com.subsonicfestival.frontend.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

/**
 * Modelo de datos del formulario EventoCreacion.
 */
public class EventoCreacionForm {

    @NotBlank
    private String nombre;

    private String descripcion;

    @NotNull
    private LocalDateTime fechaInicio;

    @NotNull
    private LocalDateTime fechaFin;

    private String nombreUbicacion;
    private String direccion;
    private String ciudad;
    private String pais;
    private Double latitud;
    private Double longitud;
    private String imagenUrl;

    @Positive
    private Integer aforo;

    @NotBlank
    private String estado = "borrador";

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
     * Devuelve el valor de descripción.
     *
     * @return valor correspondiente a descripción.
     */
    public String getDescripcion() { return descripcion; }
    /**
     * Establece el valor de descripción.
     *
     * @param descripcion Descripci?n del producto o servicio que se registra.
     */
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    /**
     * Devuelve el valor de fecha inicio.
     *
     * @return valor correspondiente a fecha inicio.
     */
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    /**
     * Establece el valor de fecha inicio.
     *
     * @param fechaInicio Fecha y hora de inicio del evento.
     */
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }
    /**
     * Devuelve el valor de fecha fin.
     *
     * @return valor correspondiente a fecha fin.
     */
    public LocalDateTime getFechaFin() { return fechaFin; }
    /**
     * Establece el valor de fecha fin.
     *
     * @param fechaFin Fecha y hora de finalizaci?n del evento.
     */
    public void setFechaFin(LocalDateTime fechaFin) { this.fechaFin = fechaFin; }
    /**
     * Devuelve el valor de nombre ubicacion.
     *
     * @return valor correspondiente a nombre ubicacion.
     */
    public String getNombreUbicacion() { return nombreUbicacion; }
    /**
     * Establece el valor de nombre ubicacion.
     *
     * @param nombreUbicacion Nombre del recinto o ubicaci?n del evento.
     */
    public void setNombreUbicacion(String nombreUbicacion) { this.nombreUbicacion = nombreUbicacion; }
    /**
     * Devuelve el valor de dirección.
     *
     * @return valor correspondiente a dirección.
     */
    public String getDireccion() { return direccion; }
    /**
     * Establece el valor de dirección.
     *
     * @param direccion Direcci?n postal asociada al perfil de usuario.
     */
    public void setDireccion(String direccion) { this.direccion = direccion; }
    /**
     * Devuelve el valor de ciudad.
     *
     * @return valor correspondiente a ciudad.
     */
    public String getCiudad() { return ciudad; }
    /**
     * Establece el valor de ciudad.
     *
     * @param ciudad Ciudad donde se celebra el evento.
     */
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    /**
     * Devuelve el valor de país.
     *
     * @return valor correspondiente a país.
     */
    public String getPais() { return pais; }
    /**
     * Establece el valor de país.
     *
     * @param pais Pa?s donde se celebra el evento.
     */
    public void setPais(String pais) { this.pais = pais; }
    /**
     * Devuelve el valor de latitud.
     *
     * @return valor correspondiente a latitud.
     */
    public Double getLatitud() { return latitud; }
    /**
     * Establece el valor de latitud.
     *
     * @param latitud Coordenada geogr?fica de latitud del evento.
     */
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    /**
     * Devuelve el valor de longitud.
     *
     * @return valor correspondiente a longitud.
     */
    public Double getLongitud() { return longitud; }
    /**
     * Establece el valor de longitud.
     *
     * @param longitud Coordenada geogr?fica de longitud del evento.
     */
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    /**
     * Devuelve el valor de imagen URL.
     *
     * @return valor correspondiente a imagen URL.
     */
    public String getImagenUrl() { return imagenUrl; }
    /**
     * Establece el valor de imagen URL.
     *
     * @param imagenUrl URL de la imagen que se mostrar? para el evento o contenido.
     */
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    /**
     * Devuelve el valor de aforo.
     *
     * @return valor correspondiente a aforo.
     */
    public Integer getAforo() { return aforo; }
    /**
     * Establece el valor de aforo.
     *
     * @param aforo Capacidad m?xima de asistentes del evento o recinto.
     */
    public void setAforo(Integer aforo) { this.aforo = aforo; }
    /**
     * Devuelve el valor de estado.
     *
     * @return valor correspondiente a estado.
     */
    public String getEstado() { return estado; }
    /**
     * Establece el valor de estado.
     *
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     */
    public void setEstado(String estado) { this.estado = estado; }
}
