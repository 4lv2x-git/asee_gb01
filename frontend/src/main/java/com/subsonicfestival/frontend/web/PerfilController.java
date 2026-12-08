package com.subsonicfestival.frontend.web;

import com.subsonicfestival.frontend.web.UsuariosAuthClient.DatosPerfil;
import com.subsonicfestival.frontend.web.dto.Usuario;
import com.subsonicfestival.frontend.web.form.PerfilForm;
import com.subsonicfestival.frontend.web.form.VerificacionForm;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC del perfil y de las operaciones de cuenta del usuario autenticado.
 *
 * <p>Coordina la sesión web con el servicio de autenticación y prepara los datos
 * que necesitan las vistas del perfil y de confirmación de eliminación.</p>
 */
@Controller
public class PerfilController {

    private final UsuariosAuthClient client;
    private final Sesion sesion;

    /**
     * Crea el controlador con el cliente del servicio de usuarios y la sesión web.
     *
     * @param client cliente HTTP del servicio de autenticación y usuarios
     * @param sesion componente que consulta, actualiza y cierra la sesión del usuario
     */
    public PerfilController(UsuariosAuthClient client, Sesion sesion) {
        this.client = client;
        this.sesion = sesion;
    }

    /**
     * Redirige la dirección antigua del perfil a su ruta vigente.
     *
     * @return redirección a la página del perfil
     */
    @GetMapping("/perfil.html")
    public String legado() {
        return "redirect:/perfil";
    }

    /**
     * Muestra los datos actuales del usuario y prepara los formularios del perfil.
     *
     * <p>Actualiza la sesión con los datos remotos cuando están disponibles y
     * redirige al acceso si la sesión no existe o ha caducado.</p>
     *
     * @param denegado indicador para mostrar el aviso de acceso denegado, si procede
     * @param sesionHttp sesión HTTP de la petición
     * @param model modelo de datos de la vista
     * @return vista del perfil o una redirección al acceso
     */
    @GetMapping("/perfil")
    public String ver(
            @RequestParam(required = false) String denegado,
            HttpSession sesionHttp,
            Model model) {
        Usuario usuario = sesion.usuario(sesionHttp);
        if (usuario == null) {
            return "redirect:/login";
        }

        try {
            Usuario actualizado = client.perfil(sesion.token(sesionHttp));
            if (actualizado != null) {
                usuario = actualizado;
                sesion.actualizarUsuario(sesionHttp, actualizado);
            }
        } catch (UsuariosAuthException ex) {
            if (ex.esSesionInvalida()) {
                sesion.cerrar(sesionHttp);
                return "redirect:/login?motivo=caducada";
            }
            model.addAttribute("error", ex.getMessage());
        }

        if ("1".equals(denegado)) {
            model.addAttribute(
                    "advertencia",
                    "El panel de administración solo está disponible para cuentas con rol de administrador.");
        }

        rellenarModelo(model, usuario, PerfilForm.desde(usuario), new VerificacionForm());
        return "perfil";
    }

    /**
     * Valida y guarda los datos editables del perfil.
     *
     * <p>Los campos de empresa solo se validan y envían para cuentas proveedoras.
     * Si falla la validación o el servicio remoto, vuelve a mostrar el formulario.</p>
     *
     * @param form valores enviados para actualizar el perfil
     * @param resultado errores de validación del formulario
     * @param sesionHttp sesión HTTP de la petición
     * @param model modelo usado al volver a mostrar el formulario
     * @param redireccion atributos temporales para mostrar el resultado tras redirigir
     * @return redirección al perfil o la vista del perfil con errores
     */
    @PostMapping("/perfil")
    public String guardar(
            @Valid @ModelAttribute("perfilForm") PerfilForm form,
            BindingResult resultado,
            HttpSession sesionHttp,
            Model model,
            RedirectAttributes redireccion) {
        Usuario usuario = sesion.usuario(sesionHttp);
        if (usuario == null) {
            return "redirect:/login";
        }

        boolean proveedor = usuario.esProveedor();
        if (proveedor && TextoFormulario.estaVacio(form.getEmpresa())) {
            resultado.rejectValue("empresa", "obligatorio", "Indica el nombre de tu empresa.");
        }
        if (proveedor && TextoFormulario.estaVacio(form.getTipoServicio())) {
            resultado.rejectValue("tipoServicio", "obligatorio", "Indica el tipo de servicio que ofreces.");
        }
        if (resultado.hasErrors()) {
            rellenarModelo(model, usuario, form, new VerificacionForm());
            return "perfil";
        }

        try {
            Usuario actualizado = client.actualizarPerfil(
                    sesion.token(sesionHttp),
                    new DatosPerfil(
                            form.getNombre().trim(),
                            TextoFormulario.limpiar(form.getDireccion()),
                            proveedor ? TextoFormulario.limpiar(form.getEmpresa()) : null,
                            proveedor ? TextoFormulario.limpiar(form.getTipoServicio()) : null,
                            proveedor ? TextoFormulario.limpiar(form.getDescripcionServicio()) : null));
            sesion.actualizarUsuario(sesionHttp, actualizado);
            redireccion.addFlashAttribute("exito", "Perfil actualizado correctamente.");
            return "redirect:/perfil";
        } catch (UsuariosAuthException ex) {
            if (ex.esSesionInvalida()) {
                sesion.cerrar(sesionHttp);
                return "redirect:/login?motivo=caducada";
            }
            model.addAttribute("error", ex.getMessage());
            rellenarModelo(model, usuario, form, new VerificacionForm());
            return "perfil";
        }
    }

    /**
     * Ejecuta la operación de los perfiles de usuario solicitada.
     *
     * @param form Datos validados enviados desde el formulario web.
     * @param resultado resultado de validación del formulario.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/perfil/verificar")
    public String verificar(
            @Valid @ModelAttribute("verificacionForm") VerificacionForm form,
            BindingResult resultado,
            HttpSession sesionHttp,
            Model model,
            RedirectAttributes redireccion) {
        Usuario usuario = sesion.usuario(sesionHttp);
        if (usuario == null) {
            return "redirect:/login";
        }

        if (resultado.hasErrors()) {
            rellenarModelo(model, usuario, PerfilForm.desde(usuario), form);
            return "perfil";
        }

        try {
            client.verificarCorreo(form.getCodigo().trim());
            Usuario actualizado = client.perfil(sesion.token(sesionHttp));
            if (actualizado != null) {
                sesion.actualizarUsuario(sesionHttp, actualizado);
            }
            redireccion.addFlashAttribute("exito", "Correo verificado correctamente.");
            return "redirect:/perfil";
        } catch (UsuariosAuthException ex) {
            if (ex.esSesionInvalida()) {
                sesion.cerrar(sesionHttp);
                return "redirect:/login?motivo=caducada";
            }
            model.addAttribute("error", ex.getMessage());
            rellenarModelo(model, usuario, PerfilForm.desde(usuario), form);
            return "perfil";
        }
    }

    /**
     * Presenta la confirmación previa a la eliminación de la cuenta.
     *
     * @param sesionHttp sesión HTTP de la petición
     * @param model modelo de la vista de confirmación
     * @return vista de confirmación o redirección al acceso si no hay sesión
     */
    @GetMapping("/perfil/eliminar")
    public String confirmarEliminacion(HttpSession sesionHttp, Model model) {
        Usuario usuario = sesion.usuario(sesionHttp);
        if (usuario == null) {
            return "redirect:/login";
        }
        prepararConfirmacion(model, usuario);
        return "confirmar-eliminar";
    }

    /**
     * Ejecuta la operación de los perfiles de usuario solicitada.
     *
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/perfil/eliminar")
    public String eliminar(HttpSession sesionHttp, Model model) {
        Usuario usuario = sesion.usuario(sesionHttp);
        if (usuario == null) {
            return "redirect:/login";
        }

        try {
            client.eliminarPerfil(sesion.token(sesionHttp));
            sesion.cerrar(sesionHttp);
            return "redirect:/login?motivo=eliminado";
        } catch (UsuariosAuthException ex) {
            if (ex.esSesionInvalida()) {
                sesion.cerrar(sesionHttp);
                return "redirect:/login?motivo=caducada";
            }
            model.addAttribute("error", ex.getMessage());
            prepararConfirmacion(model, usuario);
            return "confirmar-eliminar";
        }
    }

    /**
     * Añade al modelo los datos comunes de la vista de confirmación de borrado.
     *
     * @param model modelo que recibirá los atributos para la plantilla
     * @param usuario usuario cuya cuenta se pretende eliminar
     */
    private static void prepararConfirmacion(Model model, Usuario usuario) {
        model.addAttribute("objetivo", usuario);
        model.addAttribute("ambito", "perfil");
        model.addAttribute("accion", "/perfil/eliminar");
        model.addAttribute("volver", "/perfil");
        model.addAttribute("titulo", "Eliminar mi cuenta");
        model.addAttribute(
                "aviso",
                "Esta acción es permanente. Se borrarán tus datos de la plataforma y se cerrarán "
                        + "todas tus sesiones. No podrás recuperar la cuenta.");
        model.addAttribute("etiquetaAccion", "Eliminar cuenta");
    }

    /**
     * Registra en el modelo el usuario y los formularios mostrados en el perfil.
     *
     * @param model modelo de la vista del perfil
     * @param usuario usuario autenticado que se va a mostrar
     * @param perfilForm formulario con los datos editables del perfil
     * @param verificacionForm formulario de verificación del correo
     */
    private static void rellenarModelo(
            Model model, Usuario usuario, PerfilForm perfilForm, VerificacionForm verificacionForm) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("perfilForm", perfilForm);
        model.addAttribute("verificacionForm", verificacionForm);
    }
}
