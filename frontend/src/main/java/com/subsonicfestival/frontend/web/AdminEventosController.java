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

    public AdminEventosController(EventosClient client, Sesion sesion) {
        this.client = client;
        this.sesion = sesion;
    }

    @GetMapping("/admin/eventos")
    public String panel(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "all") String estado,
            Model model) {
        prepararPanel(q, estado, model, new EventoCreacionForm());
        return "admin-eventos";
    }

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
                limpiar(form.getNombreUbicacion()),
                limpiar(form.getDireccion()),
                limpiar(form.getCiudad()),
                limpiar(form.getPais()),
                form.getLatitud(),
                form.getLongitud());
        try {
            client.crear(sesion.token(request.getSession(false)), new EventoCreacion(
                    form.getNombre().trim(),
                    limpiar(form.getDescripcion()),
                    form.getFechaInicio().toString(),
                    form.getFechaFin().toString(),
                    ubicacion,
                    limpiar(form.getImagenUrl()),
                    form.getEstado(),
                    form.getAforo()));
            redireccion.addFlashAttribute("exito", "Festival creado correctamente.");
        } catch (ServicioExternoException ex) {
            redireccion.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/eventos";
    }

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

    private static long contarEstado(List<Evento> eventos, String estado) {
        return eventos.stream()
                .filter(evento -> estado.equalsIgnoreCase(evento.estado()))
                .count();
    }

    private static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
