package com.subsonicfestival.frontend.web;

import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArticleRegistration;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiClient.ArticleSummary;
import com.subsonicfestival.frontend.artistsblog.ArtistsBlogApiException;
import com.subsonicfestival.frontend.web.dto.Usuario;
import com.subsonicfestival.frontend.web.form.AdminBlogForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador web de AdminBlog.
 */
@Controller
public class AdminBlogController {

    private final ArtistsBlogApiClient client;
    private final Sesion sesion;

    /**
     * Crea una instancia de {@code AdminBlogController} con los valores especificados.
     *
     * @param client cliente que realiza la comunicación con el servicio.
     * @param sesion sesión asociada al usuario.
     */
    public AdminBlogController(ArtistsBlogApiClient client, Sesion sesion) {
        this.client = client;
        this.sesion = sesion;
    }

    /**
     * Prepara la vista del panel con los datos y filtros disponibles.
     *
     * @param model modelo de vista que recibirá los datos.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping("/admin/blog")
    public String panel(Model model) {
        model.addAttribute("articulos", cargarArticulos(model));
        model.addAttribute("blogForm", new AdminBlogForm());
        return "admin-blog";
    }

    /**
     * Ejecuta la operación de la gestión del blog solicitada.
     *
     * @param form Datos validados enviados desde el formulario web.
     * @param resultado resultado de validación del formulario.
     * @param request solicitud HTTP asociada a la operación.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/blog")
    public String publicar(
            @Valid @ModelAttribute("blogForm") AdminBlogForm form,
            BindingResult resultado,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            model.addAttribute("articulos", cargarArticulos(model));
            return "admin-blog";
        }

        Usuario usuario = sesion.usuario(request.getSession(false));
        try {
            client.createArticle(
                    sesion.token(request.getSession(false)),
                    new ArticleRegistration(
                            form.getTitulo().trim(),
                            form.getResumen().trim(),
                            TextoFormulario.limpiar(form.getImagen()),
                            usuario.nombre(),
                            form.getContenido().trim()));
            redireccion.addFlashAttribute("exito", "Artículo publicado correctamente.");
        } catch (ArtistsBlogApiException ex) {
            redireccion.addFlashAttribute("error", "No se pudo publicar el artículo.");
        }
        return "redirect:/admin/blog";
    }

    /**
     * Ejecuta la operación de la gestión del blog solicitada.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param request solicitud HTTP asociada a la operación.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/blog/{id}/eliminar")
    public String eliminar(
            @PathVariable String id,
            HttpServletRequest request,
            RedirectAttributes redireccion) {
        try {
            client.deleteArticle(sesion.token(request.getSession(false)), id);
            redireccion.addFlashAttribute("exito", "Artículo eliminado correctamente.");
        } catch (ArtistsBlogApiException ex) {
            redireccion.addFlashAttribute("error", "No se pudo eliminar el artículo.");
        }
        return "redirect:/admin/blog";
    }

    /**
     * Carga los artículos del blog para mostrarlos en la página.
     *
     * @param model modelo de vista que recibirá los datos.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    private List<ArticleSummary> cargarArticulos(Model model) {
        try {
            List<ArticleSummary> articulos = client.listArticles(0, 100);
            model.addAttribute("totalArticulos", articulos.size());
            return articulos;
        } catch (ArtistsBlogApiException ex) {
            model.addAttribute("error", "No se pudieron cargar los artículos del blog.");
            model.addAttribute("totalArticulos", 0);
            return List.of();
        }
    }

}
