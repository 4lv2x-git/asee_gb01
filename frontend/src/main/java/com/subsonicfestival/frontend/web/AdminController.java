package com.subsonicfestival.frontend.web;

import com.subsonicfestival.frontend.web.UsuariosAuthClient.DatosPerfil;
import com.subsonicfestival.frontend.web.dto.Usuario;
import com.subsonicfestival.frontend.web.form.AdminEdicionForm;
import com.subsonicfestival.frontend.web.form.AdminPasswordForm;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.text.Collator;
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
 * Panel de administracion para la gestion de usuarios.
 */
@Controller
public class AdminController {

    private static final Set<String> ROLES = Set.of("cliente", "proveedor", "admin", "gestor");
    private static final Set<String> ESTADOS = Set.of("activo", "suspendido");
    private static final List<String> ORDEN_ROLES = List.of("gestor", "admin", "proveedor", "cliente", "visitante");
    private static final Collator COLADOR_ES = Collator.getInstance(Locale.forLanguageTag("es"));

    private final UsuariosAuthClient client;
    private final Sesion sesion;

    /**
     * Crea una instancia de {@code AdminController} con los valores especificados.
     *
     * @param client cliente que realiza la comunicación con el servicio.
     * @param sesion sesión asociada al usuario.
     */
    public AdminController(UsuariosAuthClient client, Sesion sesion) {
        this.client = client;
        this.sesion = sesion;
    }

    /**
     * Ejecuta la operación de administración solicitada.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping("/admin.html")
    public String legado() {
        return "redirect:/admin";
    }

    /**
     * Prepara la vista del panel con los datos y filtros disponibles.
     *
     * @param q texto utilizado para buscar coincidencias.
     * @param rol Rol de acceso que se verifica o asigna al usuario.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping("/admin")
    public String panel(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "all") String rol,
            @RequestParam(required = false, defaultValue = "all") String estado,
            HttpSession sesionHttp,
            Model model) {
        String rolFiltro = ROLES.contains(rol) || "visitante".equals(rol) ? rol : "all";
        String estadoFiltro = ESTADOS.contains(estado) ? estado : "all";

        List<Usuario> usuarios = List.of();
        try {
            List<Usuario> respuesta = client.listarUsuarios(sesion.token(sesionHttp));
            usuarios = respuesta == null ? List.of() : respuesta;
        } catch (UsuariosAuthException ex) {
            if (ex.esSesionInvalida()) {
                sesion.cerrar(sesionHttp);
                return "redirect:/login?motivo=caducada";
            }
            model.addAttribute("error", ex.getMessage());
        }

        List<Usuario> filtrados = filtrar(usuarios, q, rolFiltro, estadoFiltro);

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("usuariosFiltrados", filtrados);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("rolFiltro", rolFiltro);
        model.addAttribute("estadoFiltro", estadoFiltro);
        model.addAttribute(
                "filtrado", !(q == null || q.isBlank()) || !"all".equals(rolFiltro) || !"all".equals(estadoFiltro));
        model.addAttribute("total", usuarios.size());
        model.addAttribute("clientes", contarRol(usuarios, "cliente"));
        model.addAttribute("proveedores", contarRol(usuarios, "proveedor"));
        model.addAttribute("activos", contarEstado(usuarios, "activo"));
        model.addAttribute("suspendidos", contarEstado(usuarios, "suspendido"));
        return "admin";
    }

    /**
     * Ejecuta la operación de administración solicitada.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping("/admin/{id}/editar")
    public String editar(
            @PathVariable String id,
            HttpSession sesionHttp,
            Model model,
            RedirectAttributes redireccion) {
        try {
            Usuario objetivo = buscarUsuario(id, sesion.token(sesionHttp));
            if (objetivo == null) {
                redireccion.addFlashAttribute("error", "No se ha encontrado el usuario solicitado.");
                return "redirect:/admin";
            }
            model.addAttribute("objetivo", objetivo);
            model.addAttribute("adminEdicionForm", AdminEdicionForm.desde(objetivo));
            return "admin-editar";
        } catch (UsuariosAuthException ex) {
            return gestionarError(ex, sesionHttp, redireccion, "/admin");
        }
    }

    /**
     * Gestiona la operación de edicion.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param form Datos validados enviados desde el formulario web.
     * @param resultado resultado de validación del formulario.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/{id}/editar")
    public String guardarEdicion(
            @PathVariable String id,
            @Valid @ModelAttribute("adminEdicionForm") AdminEdicionForm form,
            BindingResult resultado,
            HttpSession sesionHttp,
            Model model,
            RedirectAttributes redireccion) {
        Usuario objetivo;
        try {
            objetivo = buscarUsuario(id, sesion.token(sesionHttp));
        } catch (UsuariosAuthException ex) {
            return gestionarError(ex, sesionHttp, redireccion, "/admin");
        }
        if (objetivo == null) {
            redireccion.addFlashAttribute("error", "No se ha encontrado el usuario solicitado.");
            return "redirect:/admin";
        }

        if (objetivo.esProveedor() && TextoFormulario.estaVacio(form.getTipoServicio())) {
            resultado.rejectValue("tipoServicio", "obligatorio", "Indica el tipo de servicio.");
        }
        if (resultado.hasErrors()) {
            model.addAttribute("objetivo", objetivo);
            return "admin-editar";
        }

        try {
            Usuario actualizado = client.actualizarUsuario(
                    sesion.token(sesionHttp),
                    id,
                    new DatosPerfil(
                            form.getNombre().trim(),
                            TextoFormulario.limpiar(form.getDireccion()),
                            objetivo.esProveedor() ? TextoFormulario.limpiar(form.getTipoServicio()) : null,
                            objetivo.esProveedor() ? TextoFormulario.limpiar(form.getDescripcionServicio()) : null));

            if (Objects.equals(id, idDe(sesion.usuario(sesionHttp)))) {
                sesion.actualizarUsuario(sesionHttp, actualizado);
            }
            redireccion.addFlashAttribute(
                    "exito", "Usuario «" + actualizado.nombre() + "» actualizado correctamente.");
            return "redirect:/admin";
        } catch (UsuariosAuthException ex) {
            if (ex.esSesionInvalida()) {
                sesion.cerrar(sesionHttp);
                return "redirect:/login?motivo=caducada";
            }
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("objetivo", objetivo);
            return "admin-editar";
        }
    }

    /**
     * Cambia la operación de estado.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/{id}/estado")
    public String cambiarEstado(
            @PathVariable String id,
            HttpSession sesionHttp,
            RedirectAttributes redireccion) {
        if (Objects.equals(id, idDe(sesion.usuario(sesionHttp)))) {
            redireccion.addFlashAttribute("error", "No puedes suspender ni activar tu propia cuenta.");
            return "redirect:/admin";
        }

        try {
            Usuario objetivo = buscarUsuario(id, sesion.token(sesionHttp));
            if (objetivo == null) {
                redireccion.addFlashAttribute("error", "No se ha encontrado el usuario solicitado.");
                return "redirect:/admin";
            }

            String nuevoEstado = objetivo.estaActivo() ? "suspendido" : "activo";
            client.cambiarEstado(sesion.token(sesionHttp), id, nuevoEstado);
            redireccion.addFlashAttribute(
                    "exito",
                    "Cuenta de " + objetivo.nombre()
                            + ("suspendido".equals(nuevoEstado) ? " suspendida" : " activada")
                            + " correctamente.");
        } catch (UsuariosAuthException ex) {
            return gestionarError(ex, sesionHttp, redireccion, "/admin");
        }
        return "redirect:/admin";
    }

    /**
     * Ejecuta la operación de administración solicitada.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping("/admin/{id}/password")
    public String password(
            @PathVariable String id,
            HttpSession sesionHttp,
            Model model,
            RedirectAttributes redireccion) {
        try {
            Usuario objetivo = buscarUsuario(id, sesion.token(sesionHttp));
            if (objetivo == null) {
                redireccion.addFlashAttribute("error", "No se ha encontrado el usuario solicitado.");
                return "redirect:/admin";
            }
            model.addAttribute("objetivo", objetivo);
            model.addAttribute("adminPasswordForm", new AdminPasswordForm());
            return "admin-password";
        } catch (UsuariosAuthException ex) {
            return gestionarError(ex, sesionHttp, redireccion, "/admin");
        }
    }

    /**
     * Cambia la operación de contraseña.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param form Datos validados enviados desde el formulario web.
     * @param resultado resultado de validación del formulario.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/{id}/password")
    public String cambiarPassword(
            @PathVariable String id,
            @Valid @ModelAttribute("adminPasswordForm") AdminPasswordForm form,
            BindingResult resultado,
            HttpSession sesionHttp,
            Model model,
            RedirectAttributes redireccion) {
        if (form.getNuevaPassword() != null
                && !form.getNuevaPassword().equals(form.getNuevaPasswordConfirm())) {
            resultado.rejectValue(
                    "nuevaPasswordConfirm", "no-coincide", "Las contraseñas no coinciden.");
        }

        Usuario objetivo;
        try {
            objetivo = buscarUsuario(id, sesion.token(sesionHttp));
        } catch (UsuariosAuthException ex) {
            return gestionarError(ex, sesionHttp, redireccion, "/admin");
        }
        if (objetivo == null) {
            redireccion.addFlashAttribute("error", "No se ha encontrado el usuario solicitado.");
            return "redirect:/admin";
        }

        if (resultado.hasErrors()) {
            model.addAttribute("objetivo", objetivo);
            return "admin-password";
        }

        try {
            client.restablecerPasswordDeUsuario(sesion.token(sesionHttp), id, form.getNuevaPassword());
            if (Objects.equals(id, idDe(sesion.usuario(sesionHttp)))) {
                sesion.cerrar(sesionHttp);
                return "redirect:/login?motivo=password";
            }
            redireccion.addFlashAttribute(
                    "exito",
                    "Contraseña de " + objetivo.nombre()
                            + " actualizada. Se han invalidado sus sesiones anteriores.");
            return "redirect:/admin";
        } catch (UsuariosAuthException ex) {
            if (ex.esSesionInvalida()) {
                sesion.cerrar(sesionHttp);
                return "redirect:/login?motivo=caducada";
            }
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("objetivo", objetivo);
            return "admin-password";
        }
    }

    /**
     * Gestiona la operación de eliminacion.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping("/admin/{id}/eliminar")
    public String confirmarEliminacion(
            @PathVariable String id,
            HttpSession sesionHttp,
            Model model,
            RedirectAttributes redireccion) {
        if (Objects.equals(id, idDe(sesion.usuario(sesionHttp)))) {
            redireccion.addFlashAttribute("error", "No puedes eliminar tu propia cuenta desde el panel.");
            return "redirect:/admin";
        }

        try {
            Usuario objetivo = buscarUsuario(id, sesion.token(sesionHttp));
            if (objetivo == null) {
                redireccion.addFlashAttribute("error", "No se ha encontrado el usuario solicitado.");
                return "redirect:/admin";
            }
            model.addAttribute("objetivo", objetivo);
            model.addAttribute("ambito", "admin");
            model.addAttribute("accion", "/admin/" + id + "/eliminar");
            model.addAttribute("volver", "/admin");
            model.addAttribute("titulo", "Eliminar usuario");
            model.addAttribute(
                    "aviso",
                    "La cuenta de " + objetivo.nombre() + " (" + objetivo.correo()
                            + ") se eliminará de forma permanente. Esta acción no se puede deshacer.");
            model.addAttribute("etiquetaAccion", "Eliminar definitivamente");
            return "confirmar-eliminar";
        } catch (UsuariosAuthException ex) {
            return gestionarError(ex, sesionHttp, redireccion, "/admin");
        }
    }

    /**
     * Ejecuta la operación de administración solicitada.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/admin/{id}/eliminar")
    public String eliminar(
            @PathVariable String id,
            HttpSession sesionHttp,
            RedirectAttributes redireccion) {
        if (Objects.equals(id, idDe(sesion.usuario(sesionHttp)))) {
            redireccion.addFlashAttribute("error", "No puedes eliminar tu propia cuenta desde el panel.");
            return "redirect:/admin";
        }

        try {
            Usuario objetivo = buscarUsuario(id, sesion.token(sesionHttp));
            if (objetivo == null) {
                redireccion.addFlashAttribute("error", "No se ha encontrado el usuario solicitado.");
                return "redirect:/admin";
            }
            client.eliminarUsuario(sesion.token(sesionHttp), id);
            redireccion.addFlashAttribute("exito", "Usuario «" + objetivo.nombre() + "» eliminado correctamente.");
        } catch (UsuariosAuthException ex) {
            return gestionarError(ex, sesionHttp, redireccion, "/admin");
        }
        return "redirect:/admin";
    }

    /**
     * Busca la operación de usuario.
     *
     * @param id Identificador del recurso que se consulta, crea o modifica.
     * @param token Token de autenticaci?n que identifica la sesi?n del usuario.
     *
     * @return resultado de la operación de administración.
     */
    private Usuario buscarUsuario(String id, String token) {
        List<Usuario> usuarios = client.listarUsuarios(token);
        if (usuarios == null) {
            return null;
        }
        return usuarios.stream().filter(usuario -> Objects.equals(id, usuario.id())).findFirst().orElse(null);
    }

    /**
     * Ejecuta la operación de administración solicitada.
     *
     * @param usuarios Usuarios que se consultan o devuelven en el resultado.
     * @param q texto utilizado para buscar coincidencias.
     * @param rol Rol de acceso que se verifica o asigna al usuario.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    private static List<Usuario> filtrar(List<Usuario> usuarios, String q, String rol, String estado) {
        String termino = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return usuarios.stream()
                .filter(usuario -> coincideRol(usuario, rol))
                .filter(usuario -> coincideEstado(usuario, estado))
                .filter(usuario -> coincideTexto(usuario, termino))
                .sorted((a, b) -> {
                    int orden = Integer.compare(ordenRol(a.rol()), ordenRol(b.rol()));
                    if (orden != 0) {
                        return orden;
                    }
                    String nombreA = a.nombre() == null ? "" : a.nombre();
                    String nombreB = b.nombre() == null ? "" : b.nombre();
                    return COLADOR_ES.compare(nombreA, nombreB);
                })
                .toList();
    }

    /**
     * Comprueba la operación de rol.
     *
     * @param usuario Usuario cuya identidad o informaci?n se consulta en esta operaci?n.
     * @param rol Rol de acceso que se verifica o asigna al usuario.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    private static boolean coincideRol(Usuario usuario, String rol) {
        if ("all".equals(rol)) {
            return true;
        }
        if ("visitante".equals(rol)) {
            return usuario.rol() == null || !ROLES.contains(usuario.rol());
        }
        return Objects.equals(rol, usuario.rol());
    }

    /**
     * Comprueba la operación de estado.
     *
     * @param usuario Usuario cuya identidad o informaci?n se consulta en esta operaci?n.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    private static boolean coincideEstado(Usuario usuario, String estado) {
        return "all".equals(estado) || Objects.equals(estado, usuario.estado());
    }

    /**
     * Comprueba la operación de texto.
     *
     * @param usuario Usuario cuya identidad o informaci?n se consulta en esta operaci?n.
     * @param termino Texto que se usa como criterio de b?squeda.
     *
     * @return {@code true} si se cumple la condición descrita; {@code false} en caso contrario.
     */
    private static boolean coincideTexto(Usuario usuario, String termino) {
        if (termino.isEmpty()) {
            return true;
        }
        return Stream.of(
                        usuario.nombre(),
                        usuario.correo(),
                        usuario.tipoServicio(),
                        usuario.id())
                .anyMatch(valor -> valor != null && valor.toLowerCase(Locale.ROOT).contains(termino));
    }

    /**
     * Gestiona la operación de rol.
     *
     * @param rol Rol de acceso que se verifica o asigna al usuario.
     *
     * @return resultado de la operación de administración.
     */
    private static int ordenRol(String rol) {
        int indice = ORDEN_ROLES.indexOf(rol == null ? "visitante" : rol);
        return indice < 0 ? ORDEN_ROLES.size() : indice;
    }

    /**
     * Cuenta la operación de rol.
     *
     * @param usuarios Usuarios que se consultan o devuelven en el resultado.
     * @param rol Rol de acceso que se verifica o asigna al usuario.
     *
     * @return resultado de la operación de administración.
     */
    private static long contarRol(List<Usuario> usuarios, String rol) {
        return usuarios.stream().filter(usuario -> Objects.equals(rol, usuario.rol())).count();
    }

    /**
     * Cuenta la operación de estado.
     *
     * @param usuarios Usuarios que se consultan o devuelven en el resultado.
     * @param estado Estado actual o estado solicitado del recurso, seg?n la operaci?n.
     *
     * @return resultado de la operación de administración.
     */
    private static long contarEstado(List<Usuario> usuarios, String estado) {
        return usuarios.stream().filter(usuario -> Objects.equals(estado, usuario.estado())).count();
    }

    /**
     * Gestiona la operación de de.
     *
     * @param usuario Usuario cuya identidad o informaci?n se consulta en esta operaci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    private static String idDe(Usuario usuario) {
        return usuario == null ? null : usuario.id();
    }

    /**
     * Gestiona la operación de error.
     *
     * @param ex Excepci?n capturada cuyo estado y mensaje se convierten en respuesta.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     * @param destino Nombre de la vista o ruta local a la que se redirige.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    private String gestionarError(
            UsuariosAuthException ex, HttpSession sesionHttp, RedirectAttributes redireccion, String destino) {
        if (ex.esSesionInvalida()) {
            sesion.cerrar(sesionHttp);
            return "redirect:/login?motivo=caducada";
        }
        redireccion.addFlashAttribute("error", ex.getMessage());
        return "redirect:" + destino;
    }

}
