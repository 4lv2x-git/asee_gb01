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

@Controller
public class AdminBlogController {

    private final ArtistsBlogApiClient client;
    private final Sesion sesion;

    public AdminBlogController(ArtistsBlogApiClient client, Sesion sesion) {
        this.client = client;
        this.sesion = sesion;
    }

    @GetMapping("/admin/blog")
    public String panel(Model model) {
        model.addAttribute("articulos", cargarArticulos(model));
        model.addAttribute("blogForm", new AdminBlogForm());
        return "admin-blog";
    }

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
                            limpiar(form.getImagen()),
                            usuario.nombre(),
                            form.getContenido().trim()));
            redireccion.addFlashAttribute("exito", "Artículo publicado correctamente.");
        } catch (ArtistsBlogApiException ex) {
            redireccion.addFlashAttribute("error", "No se pudo publicar el artículo.");
        }
        return "redirect:/admin/blog";
    }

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

    private static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
