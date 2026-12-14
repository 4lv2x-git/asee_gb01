package com.subsonicfestival.frontend.web;

import com.subsonicfestival.frontend.web.EventosClient.Evento;
import com.subsonicfestival.frontend.web.EventosClient.EventoCreacion;
import com.subsonicfestival.frontend.web.EventosClient.Ubicacion;
import com.subsonicfestival.frontend.web.Sesion;
import com.subsonicfestival.frontend.web.form.EventoCreacionForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Panel de administracion para consultar los festivales publicados por
 * {@code service-festivals}.
 */
@Controller
public class AdminEventosController {

    private static final Set<String> ESTADOS =
            Set.of("publicado", "borrador", "cancelado", "finalizado");
    private static final Collator COLADOR_ES = Collator.getInstance(Locale.forLanguageTag("es"));

    private final EventosClient client;
    private final Sesion sesion;

    /**
     * Crea una instancia de {@code AdminEventosController} con los valores especificados.
     *
     * @param client cliente que realiza la comunicación con el servicio.
     * @param sesion sesión asociada al usuario.
     */
    public AdminEventosController(EventosClient client, Sesion sesion) {
        this.client = client;
        this.sesion = sesion;
    }

    /**
     * Prepara la vista del panel con los datos y filtros disponibles.
     *
     * @param q texto utilizado para buscar coincidencias.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param model modelo de vista que recibirá los datos.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping("/admin/eventos")
    public String panel(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "all") String estado,
            Model model) {
        prepararPanel(q, estado, model, new EventoCreacionForm());
        return "admin-eventos";
    }

    /**
     * Crea el recurso a partir de los datos validados del formulario.
     *
     * @param form Datos validados enviados desde el formulario web.
     * @param resultado resultado de validación del formulario.
     * @param request solicitud HTTP asociada a la operación.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/eventos")
    public String crear(
            @Valid @ModelAttribute("eventoForm") EventoCreacionForm form,
            BindingResult resultado,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redireccion) {
        if (form.getFechaInicio() != null
                && form.getFechaFin() != null
                && form.getFechaFin().isBefore(form.getFechaInicio())) {
            resultado.rejectValue("fechaFin", "fecha-invalida",
                    "La fecha de fin debe ser posterior a la fecha de inicio.");
        }
        if (form.getEstado() == null || !ESTADOS.contains(form.getEstado())) {
            resultado.rejectValue("estado", "estado-invalido", "El estado indicado no es válido.");
        }
        if ((form.getLatitud() == null) != (form.getLongitud() == null)) {
            resultado.rejectValue("latitud", "coordenadas-incompletas",
                    "Indica latitud y longitud para mostrar el marcador en el mapa.");
        }
        if (form.getLatitud() != null
                && (form.getLatitud() < -90 || form.getLatitud() > 90)) {
            resultado.rejectValue("latitud", "latitud-invalida", "La latitud debe estar entre -90 y 90.");
        }
        if (form.getLongitud() != null
                && (form.getLongitud() < -180 || form.getLongitud() > 180)) {
            resultado.rejectValue("longitud", "longitud-invalida",
                    "La longitud debe estar entre -180 y 180.");
        }
        if (resultado.hasErrors()) {
            prepararPanel("", "all", model, form);
            return "admin-eventos";
        }

        Ubicacion ubicacion = new Ubicacion(
                TextoFormulario.limpiar(form.getNombreUbicacion()),
                TextoFormulario.limpiar(form.getDireccion()),
                TextoFormulario.limpiar(form.getCiudad()),
                TextoFormulario.limpiar(form.getPais()),
                form.getLatitud(),
                form.getLongitud());
        try {
            client.crear(sesion.token(request.getSession(false)), new EventoCreacion(
                    form.getNombre().trim(),
                    TextoFormulario.limpiar(form.getDescripcion()),
                    form.getFechaInicio().toString(),
                    form.getFechaFin().toString(),
                    ubicacion,
                    TextoFormulario.limpiar(form.getImagenUrl()),
                    form.getEstado(),
                    form.getAforo()));
            redireccion.addFlashAttribute("exito", "Festival creado correctamente.");
        } catch (ServicioExternoException ex) {
            redireccion.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/eventos";
    }

    /**
     * Cambia la operación de estado.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param request solicitud HTTP asociada a la operación.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/eventos/{id}/estado")
    public String cambiarEstado(
            @PathVariable String id,
            @RequestParam String estado,
            HttpServletRequest request,
            RedirectAttributes redireccion) {
        if (!ESTADOS.contains(estado)) {
            redireccion.addFlashAttribute("error", "El estado indicado no es válido.");
            return "redirect:/admin/eventos";
        }
        try {
            client.cambiarEstado(id, estado, sesion.token(request.getSession(false)));
            redireccion.addFlashAttribute("exito", "Estado del festival actualizado.");
        } catch (ServicioExternoException ex) {
            redireccion.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/eventos";
    }

    /**
     * Ejecuta la operación de la gestión de eventos solicitada.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param request solicitud HTTP asociada a la operación.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/eventos/{id}/eliminar")
    public String eliminar(
            @PathVariable String id,
            HttpServletRequest request,
            RedirectAttributes redireccion) {
        try {
            client.eliminar(id, sesion.token(request.getSession(false)));
            redireccion.addFlashAttribute("exito", "Festival eliminado correctamente.");
        } catch (ServicioExternoException ex) {
            redireccion.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/eventos";
    }

    /**
     * Prepara la operación de panel.
     *
     * @param q texto utilizado para buscar coincidencias.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param model modelo de vista que recibirá los datos.
     * @param form Datos validados enviados desde el formulario web.
     */
    private void prepararPanel(
            String q,
            String estado,
            Model model,
            EventoCreacionForm form) {
        List<Evento> eventos = List.of();
        try {
            eventos = client.listar();
        } catch (ServicioExternoException ex) {
            model.addAttribute("error", ex.getMessage());
        }

        String estadoFiltro = ESTADOS.contains(estado) ? estado : "all";
        List<Evento> filtrados = filtrar(eventos, q, estadoFiltro);

        model.addAttribute("eventosFiltrados", filtrados);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("estadoFiltro", estadoFiltro);
        model.addAttribute(
                "filtrado",
                !(q == null || q.isBlank()) || !"all".equals(estadoFiltro));
        model.addAttribute("totalEventos", eventos.size());
        model.addAttribute("publicados", contarEstado(eventos, "publicado"));
        model.addAttribute("borradores", contarEstado(eventos, "borrador"));
        model.addAttribute("cancelados", contarEstado(eventos, "cancelado"));
        model.addAttribute("aforoTotal", eventos.stream()
                .map(Evento::aforo)
                .filter(Objects::nonNull)
                .mapToLong(Integer::longValue)
                .sum());
        model.addAttribute("eventoForm", form);
    }

    /**
     * Ejecuta la operación de la gestión de eventos solicitada.
     *
     * @param eventos Eventos incluidos en el resultado de la consulta.
     * @param q texto utilizado para buscar coincidencias.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    private static List<Evento> filtrar(List<Evento> eventos, String q, String estado) {
        String termino = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return eventos.stream()
                .filter(evento -> "all".equals(estado) || estado.equalsIgnoreCase(evento.estado()))
                .filter(evento -> coincideTexto(evento, termino))
                .sorted(Comparator
                        .comparing((Evento evento) -> evento.fechaInicio() == null ? "" : evento.fechaInicio())
                        .thenComparing(evento -> evento.nombre() == null ? "" : evento.nombre(), COLADOR_ES))
                .toList();
    }

    /**
     * Comprueba la operación de texto.
     *
     * @param evento Evento cuyos datos o pases se consultan.
     * @param termino Texto que se usa como criterio de b?squeda.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    private static boolean coincideTexto(Evento evento, String termino) {
        if (termino.isEmpty()) {
            return true;
        }
        return Stream.of(
                        evento.nombre(),
                        evento.descripcion(),
                        evento.id(),
                        evento.ubicacion() == null ? null : evento.ubicacion().ciudad(),
                        evento.ubicacion() == null ? null : evento.ubicacion().pais())
                .anyMatch(valor -> valor != null && valor.toLowerCase(Locale.ROOT).contains(termino));
    }

    /**
     * Cuenta la operación de estado.
     *
     * @param eventos Eventos incluidos en el resultado de la consulta.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     *
     * @return resultado de la operación de la gestión de eventos.
     */
    private static long contarEstado(List<Evento> eventos, String estado) {
        return eventos.stream()
                .filter(evento -> estado.equalsIgnoreCase(evento.estado()))
                .count();
    }

}
