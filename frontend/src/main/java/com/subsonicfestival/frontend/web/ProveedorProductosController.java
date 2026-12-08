package com.subsonicfestival.frontend.web;

import com.subsonicfestival.frontend.web.InventarioClient.Producto;
import com.subsonicfestival.frontend.web.InventarioClient.ProductoCreacion;
import com.subsonicfestival.frontend.web.form.ProductoProveedorForm;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProveedorProductosController {

    private final InventarioClient inventario;
    private final Sesion sesion;

    public ProveedorProductosController(InventarioClient inventario, Sesion sesion) {
        this.inventario = inventario;
        this.sesion = sesion;
    }

    @GetMapping("/proveedor/productos")
    public String productos(HttpSession sesionHttp, Model model) {
        model.addAttribute("productoForm", new ProductoProveedorForm());
        cargarProductos(sesionHttp, model);
        return "proveedor-productos";
    }

    @PostMapping("/proveedor/productos")
    public String publicar(
            @Valid @ModelAttribute("productoForm") ProductoProveedorForm form,
            BindingResult resultado,
            HttpSession sesionHttp,
            Model model,
            RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            cargarProductos(sesionHttp, model);
            return "proveedor-productos";
        }

        try {
            inventario.crearProducto(
                    sesion.token(sesionHttp),
                    new ProductoCreacion(
                            form.getNombre().trim(),
                            limpiar(form.getDescripcion()),
                            form.getPrecio(),
                            "merchandising",
                            form.getStockDisponible()));
            redireccion.addFlashAttribute("exito", "El producto se ha publicado en la tienda.");
            return "redirect:/proveedor/productos";
        } catch (ServicioExternoException exception) {
            model.addAttribute("error", exception.getMessage());
            cargarProductos(sesionHttp, model);
            return "proveedor-productos";
        }
    }

    @PostMapping("/proveedor/productos/{id}/eliminar")
    public String eliminar(
            @PathVariable String id,
            HttpSession sesionHttp,
            RedirectAttributes redireccion) {
        try {
            inventario.eliminarProducto(sesion.token(sesionHttp), id);
            redireccion.addFlashAttribute("exito", "El producto se ha retirado de la tienda.");
        } catch (ServicioExternoException exception) {
            redireccion.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/proveedor/productos";
    }

    private void cargarProductos(HttpSession sesionHttp, Model model) {
        try {
            List<Producto> productos = inventario.listarPropios(sesion.token(sesionHttp));
            model.addAttribute("productos", productos);
        } catch (ServicioExternoException exception) {
            model.addAttribute("productos", List.of());
            model.addAttribute("error", exception.getMessage());
        }
    }

    private static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
