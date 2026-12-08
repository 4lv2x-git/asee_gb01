package com.subsonicfestival.frontend.web;

import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArtistDetail;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArtistRegistration;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArtistSummary;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.SocialLinks;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiException;
import com.subsonicfestival.frontend.web.form.AdminArtistaForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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
 * Panel de administracion de artistas, alimentado por el servicio Artists & Blog.
 *
 * <p>La consulta y retirada de fichas se realiza a traves del microservicio.</p>
 */
@Controller
public class AdminArtistasController {

    private static final String SERVICIO_NO_DISPONIBLE =
            "No se pudo contactar con el servicio de artistas. Comprueba que service-artists-blog está en marcha.";
    private static final Collator COLADOR_ES = Collator.getInstance(Locale.forLanguageTag("es"));

    private final ArtistsBlogApiClient client;
    private final Sesion sesion;

    /**
     * Crea una instancia de {@code AdminArtistasController} con los valores especificados.
     *
     * @param client cliente que realiza la comunicación con el servicio.
     * @param sesion sesión asociada al usuario.
     */
    public AdminArtistasController(ArtistsBlogApiClient client, Sesion sesion) {
        this.client = client;
        this.sesion = sesion;
    }

    /**
     * Prepara la vista del panel con los datos y filtros disponibles.
     *
     * @param q texto utilizado para buscar coincidencias.
     * @param model modelo de vista que recibirá los datos.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping("/admin/artistas")
    public String panel(@RequestParam(required = false, defaultValue = "") String q, Model model) {
        prepararPanel(q, model, new AdminArtistaForm());
        return "admin-artistas";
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
    @PostMapping("/admin/artistas")
    public String crear(
            @Valid @ModelAttribute("artistaForm") AdminArtistaForm form,
            BindingResult resultado,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            prepararPanel("", model, form);
            return "admin-artistas";
        }
        try {
            client.createArtist(
                    sesion.token(request.getSession(false)),
                    new ArtistRegistration(
                            form.getNombre().trim(),
                            form.getBiografia().trim(),
                            TextoFormulario.limpiar(form.getImagen()),
                            new SocialLinks(null, null, null),
                            List.of()));
            redireccion.addFlashAttribute("exito", "Artista creado correctamente.");
        } catch (ArtistsBlogApiException ex) {
            redireccion.addFlashAttribute("error", "No se pudo crear el artista.");
        }
        return "redirect:/admin/artistas";
    }

    /**
     * Prepara la operación de panel.
     *
     * @param q texto utilizado para buscar coincidencias.
     * @param model modelo de vista que recibirá los datos.
     * @param form Datos validados enviados desde el formulario web.
     */
    private void prepararPanel(String q, Model model, AdminArtistaForm form) {
        List<Ficha> fichas = List.of();
        try {
            fichas = cargarFichas();
        } catch (ArtistsBlogApiException ex) {
            model.addAttribute("error", SERVICIO_NO_DISPONIBLE);
        }

        String termino = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        List<Ficha> filtradas = fichas.stream()
                .filter(ficha -> coincide(ficha, termino))
                .sorted(Comparator.comparing(Ficha::nombre, COLADOR_ES))
                .toList();

        model.addAttribute("fichas", filtradas);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("filtrado", !termino.isEmpty());
        model.addAttribute("totalArtistas", fichas.size());
        model.addAttribute("conImagen", fichas.stream().filter(ficha -> !ficha.imagen().isEmpty()).count());
        model.addAttribute("conBiografia", fichas.stream().filter(ficha -> !ficha.biografia().isEmpty()).count());
        model.addAttribute("conEventos", fichas.stream().filter(ficha -> ficha.eventosVinculados() > 0).count());
        model.addAttribute("conCanciones", fichas.stream().filter(ficha -> ficha.canciones() > 0).count());
        model.addAttribute("artistaForm", form);
    }

    /**
     * Ejecuta la operación de la gestión de artistas solicitada.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param request solicitud HTTP asociada a la operación.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/artistas/{id}/eliminar")
    public String eliminar(
            @PathVariable String id,
            HttpServletRequest request,
            RedirectAttributes redireccion) {
        try {
            client.deleteArtist(sesion.token(request.getSession(false)), id);
            redireccion.addFlashAttribute("exito", "Artista eliminado correctamente.");
        } catch (ArtistsBlogApiException ex) {
            redireccion.addFlashAttribute("error", "No se pudo eliminar el artista.");
        }
        return "redirect:/admin/artistas";
    }

    /**
     * Carga las fichas de artistas para mostrarlas en la página.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    private List<Ficha> cargarFichas() {
        List<Ficha> fichas = new ArrayList<>();
        List<ArtistSummary> artistas = client.listArtists();
        if (artistas == null) {
            return fichas;
        }
        for (ArtistSummary artista : artistas) {
            // El listado publico solo trae id, nombre e imagen. La ficha completa
            // se consulta aparte; si falla una ficha concreta se conserva el resumen.
            ArtistDetail detalle = null;
            try {
                detalle = client.getArtist(artista.id());
            } catch (ArtistsBlogApiException ex) {
                detalle = null;
            }
            fichas.add(new Ficha(
                    valor(artista.id()),
                    valor(artista.nombre()),
                    urlSegura(artista.imagen()),
                    detalle == null ? "" : valor(detalle.biografia()),
                    detalle == null ? 0 : detalle.eventosVinculados().size(),
                    detalle == null ? 0 : detalle.cancionesDestacadas().size(),
                    enlacesSociales(detalle == null ? null : detalle.redesSociales())));
        }
        return fichas;
    }

    /**
     * Ejecuta la operación de la gestión de artistas solicitada.
     *
     * @param ficha Datos de la ficha de artista que se va a guardar.
     * @param termino Texto que se usa como criterio de b?squeda.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    private static boolean coincide(Ficha ficha, String termino) {
        if (termino.isEmpty()) {
            return true;
        }
        return Stream.of(ficha.nombre(), ficha.id(), ficha.biografia())
                .anyMatch(valor -> valor.toLowerCase(Locale.ROOT).contains(termino));
    }

    /**
     * Devuelve los enlaces sociales asociados al artista.
     *
     * @param redes Enlaces de redes sociales asociados al artista.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    private static List<Enlace> enlacesSociales(SocialLinks redes) {
        if (redes == null) {
            return List.of();
        }
        List<Enlace> enlaces = new ArrayList<>();
        anadirEnlace(enlaces, "Instagram", redes.instagram());
        anadirEnlace(enlaces, "Twitter", redes.twitter());
        anadirEnlace(enlaces, "Web", redes.web());
        return List.copyOf(enlaces);
    }

    /**
     * Añade la operación de enlace.
     *
     * @param enlaces Enlaces externos asociados al contenido.
     * @param etiqueta Etiqueta que clasifica el contenido.
     * @param url URL del endpoint remoto al que se env?a la solicitud.
     */
    private static void anadirEnlace(List<Enlace> enlaces, String etiqueta, String url) {
        String segura = urlSegura(url);
        if (!segura.isEmpty()) {
            enlaces.add(new Enlace(etiqueta, segura));
        }
    }

    /**
     * Gestiona la operación de segura.
     *
     * @param valor Valor que se valida o se asigna al campo correspondiente.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    private static String urlSegura(String valor) {
        if (valor == null || valor.isBlank()) {
            return "";
        }
        String recortado = valor.trim();
        return recortado.startsWith("http://") || recortado.startsWith("https://") ? recortado : "";
    }

    /**
     * Ejecuta la operación de la gestión de artistas solicitada.
     *
     * @param texto Texto que se normaliza, busca o muestra.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    private static String valor(String texto) {
        return texto == null ? "" : texto;
    }

    /**
     * Datos de presentación de un artista en el panel de administración.
     *
     * @param id identificador de ficha.
     * @param nombre nombre.
     * @param imagen URL de la imagen.
     * @param biografia biografía.
     * @param eventosVinculados eventos asociados.
     * @param canciones valor de canciones asociado al tipo Ficha.
     * @param enlaces valor de enlaces asociado al tipo Ficha.
     */
    public record Ficha(
            String id,
            String nombre,
            String imagen,
            String biografia,
            int eventosVinculados,
            int canciones,
            List<Enlace> enlaces) {
    }

    /**
     * Enlace social asociado a un artista.
     *
     * @param etiqueta valor de etiqueta asociado al tipo Enlace.
     * @param url valor de url asociado al tipo Enlace.
     */
    public record Enlace(String etiqueta, String url) {
    }
}
