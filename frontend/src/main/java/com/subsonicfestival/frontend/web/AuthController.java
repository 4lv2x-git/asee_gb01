package com.subsonicfestival.frontend.web;

import com.subsonicfestival.frontend.web.dto.TokenResponse;
import com.subsonicfestival.frontend.web.dto.Usuario;
import com.subsonicfestival.frontend.web.form.LoginForm;
import com.subsonicfestival.frontend.web.form.RecuperacionForm;
import com.subsonicfestival.frontend.web.form.RegistroForm;
import com.subsonicfestival.frontend.web.form.RestablecimientoForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Set;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gestiona las vistas y solicitudes de acceso, registro y recuperacion de cuenta.
 */
@Controller
public class AuthController {

    private static final Set<String> VISTAS = Set.of("login", "registro", "recuperar");

    private final UsuariosAuthClient client;
    private final Sesion sesion;

    /**
     * Crea el controlador de autenticacion con los clientes de sesion y usuarios.
     *
     * @param client cliente del microservicio de usuarios y autenticacion
     * @param sesion gestor de la sesion autenticada en la aplicacion web
     */
    public AuthController(UsuariosAuthClient client, Sesion sesion) {
        this.client = client;
        this.sesion = sesion;
    }

    /**
     * Ejecuta la operación de la autenticación de usuarios solicitada.
     *
     * @param vista Identificador de la vista de autenticaci?n que se mostrar?.
     * @param motivo C?digo que determina el mensaje contextual que se presenta.
     * @param next Ruta local solicitada para continuar despu?s de iniciar sesi?n.
     * @param request solicitud HTTP asociada a la operación.
     * @param sesionHttp Sesi?n HTTP desde la que se lee o modifica la autenticaci?n local.
     * @param model modelo de vista que recibirá los datos.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @GetMapping({"/login", "/login.html"})
    public String login(
            @RequestParam(required = false) String vista,
            @RequestParam(required = false) String motivo,
            @RequestParam(required = false) String next,
            HttpServletRequest request,
            HttpSession sesionHttp,
            Model model) {
        LoginForm loginForm = new LoginForm();
        loginForm.setNext(next);
        Object correoPrellenado = request.getAttribute("correoPrellenado");
        if (correoPrellenado instanceof String correo && !correo.isBlank()) {
            loginForm.setCorreo(correo);
        }
        model.addAttribute("loginForm", loginForm);

        if (sesion.activa(sesionHttp)) {
            model.addAttribute("sesionActiva", sesion.usuario(sesionHttp));
        }
        mensajePorMotivo(motivo, model);
        prepararFormularios(model, normalizarVista(vista));
        return "login";
    }

    /**
     * Valida las credenciales, inicia la sesion y redirige al destino autorizado.
     *
     * @param form credenciales y destino opcional del usuario
     * @param resultado errores de validacion del formulario
     * @param sesionHttp sesion HTTP que recibira la identidad autenticada
     * @param model modelo de la pagina para errores de acceso
     * @return redireccion al area privada o plantilla de acceso
     */
    @PostMapping("/login")
    public String entrar(
            @Valid @ModelAttribute("loginForm") LoginForm form,
            BindingResult resultado,
            HttpSession sesionHttp,
            Model model) {
        if (resultado.hasErrors()) {
            prepararFormularios(model, "login");
            return "login";
        }

        try {
            TokenResponse token = client.login(form.getCorreo().trim(), form.getPassword());
            Usuario usuario = client.perfil(token.accessToken());
            sesion.iniciar(sesionHttp, token, usuario);
            return "redirect:" + destinoSeguro(form.getNext(), usuario);
        } catch (UsuariosAuthException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormularios(model, "login");
            return "login";
        }
    }

    /**
     * Valida y envia el registro de una cuenta nueva al servicio de usuarios.
     *
     * @param form datos de cuenta y, si corresponde, datos del proveedor
     * @param resultado errores de validacion del formulario
     * @param model modelo de la pagina para volver a mostrar el formulario
     * @param redireccion atributos temporales para la pagina siguiente
     * @return redireccion al acceso tras el registro o plantilla con errores
     */
    @PostMapping("/registro")
    public String registrar(
            @Valid @ModelAttribute("registroForm") RegistroForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redireccion) {
        if (form.getPassword() != null
                && !form.getPassword().equals(form.getPasswordConfirm())) {
            resultado.rejectValue("passwordConfirm", "no-coincide", "Las contraseñas no coinciden.");
        }
        if ("proveedor".equals(form.getRol()) && TextoFormulario.estaVacio(form.getTipoServicio())) {
            resultado.rejectValue("tipoServicio", "obligatorio", "Indica el tipo de servicio que ofreces.");
        }
        if ("proveedor".equals(form.getRol()) && TextoFormulario.estaVacio(form.getEmpresa())) {
            resultado.rejectValue("empresa", "obligatorio", "Indica el nombre de tu empresa.");
        }
        if (resultado.hasErrors()) {
            prepararFormularios(model, "registro");
            return "login";
        }

        try {
            client.registrar(
                    form.getNombre().trim(),
                    form.getCorreo().trim(),
                    form.getPassword(),
                    form.getRol(),
                    "proveedor".equals(form.getRol()) ? TextoFormulario.limpiar(form.getEmpresa()) : null,
                    "proveedor".equals(form.getRol()) ? TextoFormulario.limpiar(form.getTipoServicio()) : null,
                    "proveedor".equals(form.getRol()) ? TextoFormulario.limpiar(form.getDescripcionServicio()) : null);
            redireccion.addFlashAttribute(
                    "exito",
                    "Cuenta creada correctamente. Ya puedes iniciar sesión. Si el envío de correo está "
                            + "configurado, recibirás un código para verificar tu dirección.");
            redireccion.addFlashAttribute("correoPrellenado", form.getCorreo().trim());
            return "redirect:/login";
        } catch (UsuariosAuthException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormularios(model, "registro");
            return "login";
        }
    }

    /**
     * Solicita la operación de recuperacion.
     *
     * @param form Datos validados enviados desde el formulario web.
     * @param resultado resultado de validación del formulario.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/recuperar")
    public String solicitarRecuperacion(
            @Valid @ModelAttribute("recuperacionForm") RecuperacionForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            prepararFormularios(model, "recuperar");
            return "login";
        }

        try {
            client.recuperarPassword(form.getCorreo().trim());
            redireccion.addFlashAttribute(
                    "exito",
                    "Si el correo está registrado, se ha generado un código de recuperación. "
                            + "Introduce el código recibido para elegir una nueva contraseña.");
            redireccion.addFlashAttribute("correoRecuperacion", form.getCorreo().trim());
            return "redirect:/login?vista=recuperar";
        } catch (UsuariosAuthException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormularios(model, "recuperar");
            return "login";
        }
    }

    /**
     * Ejecuta la operación de la autenticación de usuarios solicitada.
     *
     * @param form Datos validados enviados desde el formulario web.
     * @param resultado resultado de validación del formulario.
     * @param model modelo de vista que recibirá los datos.
     * @param redireccion Atributos temporales que Spring conservar? al completar la redirecci?n.
     *
     * @return nombre de la vista web que se debe renderizar.
     */
    @PostMapping("/restablecer")
    public String restablecer(
            @Valid @ModelAttribute("restablecimientoForm") RestablecimientoForm form,
            BindingResult resultado,
            Model model,
            RedirectAttributes redireccion) {
        if (form.getNuevaPassword() != null
                && !form.getNuevaPassword().equals(form.getNuevaPasswordConfirm())) {
            resultado.rejectValue(
                    "nuevaPasswordConfirm", "no-coincide", "Las contraseñas no coinciden.");
        }
        if (resultado.hasErrors()) {
            prepararFormularios(model, "recuperar");
            return "login";
        }

        try {
            client.restablecerPassword(form.getCodigo().trim(), form.getNuevaPassword());
            redireccion.addFlashAttribute(
                    "exito", "Contraseña actualizada. Ya puedes iniciar sesión con tus nuevas credenciales.");
            return "redirect:/login";
        } catch (UsuariosAuthException ex) {
            model.addAttribute("error", ex.getMessage());
            prepararFormularios(model, "recuperar");
            return "login";
        }
    }

    /**
     * Revoca el token remoto cuando es posible y siempre cierra la sesion local.
     *
     * @param sesionHttp sesion HTTP que se debe invalidar localmente
     * @return redireccion a la pagina principal
     */
    @PostMapping("/logout")
    public String salir(HttpSession sesionHttp) {
        String token = sesion.token(sesionHttp);
        if (token != null) {
            try {
                client.logout(token);
            } catch (UsuariosAuthException ignored) {
                // La sesion local se cierra aunque la API no responda.
            }
        }
        sesion.cerrar(sesionHttp);
        return "redirect:/index.html";
    }

    /**
     * Destino del enlace "Acceso" de la pagina principal: lleva al area privada
     * correspondiente si ya hay sesion iniciada o al formulario de acceso si no.
     */
    /**
     * Dirige al usuario al acceso o al area privada correspondiente a su rol.
     *
     * @param request solicitud HTTP desde la que se obtiene la sesion actual
     * @return redireccion al acceso, al panel de gestion o al perfil
     */
    @GetMapping("/cuenta")
    public String cuenta(HttpServletRequest request) {
        HttpSession sesionHttp = request.getSession(false);
        if (!sesion.activa(sesionHttp)) {
            return "redirect:/login";
        }
        Usuario usuario = sesion.usuario(sesionHttp);
        return "redirect:" + (usuario != null && usuario.esAdmin() ? "/admin" : "/perfil");
    }

    /**
     * Completa el modelo con la vista activa y todos los formularios requeridos.
     *
     * @param model modelo asociado a la plantilla
     * @param vista identificador normalizado de la seccion activa
     */
    private void prepararFormularios(Model model, String vista) {
        model.addAttribute("vista", vista);
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        if (!model.containsAttribute("registroForm")) {
            model.addAttribute("registroForm", new RegistroForm());
        }
        if (!model.containsAttribute("recuperacionForm")) {
            model.addAttribute("recuperacionForm", new RecuperacionForm());
        }
        if (!model.containsAttribute("restablecimientoForm")) {
            model.addAttribute("restablecimientoForm", new RestablecimientoForm());
        }
    }

    /**
     * Acepta solo los identificadores de vista definidos por el controlador.
     *
     * @param vista identificador recibido desde la solicitud
     * @return identificador permitido o la vista de acceso predeterminada
     */
    private static String normalizarVista(String vista) {
        return vista != null && VISTAS.contains(vista) ? vista : "login";
    }

    /**
     * Evita redirecciones externas y el retorno a formularios de acceso.
     *
     * @param next destino solicitado por el usuario
     * @param usuario identidad autenticada que determina el destino predeterminado
     * @return ruta local segura a la que continuar
     */
    private static String destinoSeguro(String next, Usuario usuario) {
        if (next != null
                && next.startsWith("/")
                && !next.startsWith("//")
                && !next.startsWith("/login")) {
            return next;
        }
        return usuario.esAdmin() ? "/admin" : "/perfil";
    }

    /**
     * Traduce un motivo conocido en un mensaje visible en la pagina de acceso.
     *
     * @param motivo codigo de contexto recibido en la URL
     * @param model modelo donde se escribira el mensaje, si corresponde
     */
    private static void mensajePorMotivo(String motivo, Model model) {
        if (motivo == null) {
            return;
        }
        switch (motivo) {
            case "caducada" -> alerta(
                    model, "warning", "Tu sesión ha caducado. Vuelve a iniciar sesión para continuar.");
            case "suspendido" -> alerta(
                    model,
                    "error",
                    "Tu cuenta está suspendida. Contacta con el equipo de Subsonic Festival si necesitas ayuda.");
            case "eliminado" -> alerta(model, "success", "Tu cuenta se ha eliminado correctamente.");
            case "password" -> alerta(
                    model,
                    "success",
                    "Tu contraseña se ha actualizado. Vuelve a iniciar sesión con tus nuevas credenciales.");
            case "denegado" -> alerta(
                    model,
                    "error",
                    "Tu tipo de cuenta no tiene permiso para acceder a esa sección.");
            default -> {
                // Sin mensaje adicional.
            }
        }
    }

    /**
     * Anade al modelo los atributos comunes de una alerta.
     *
     * @param model modelo de la vista
     * @param tipo categoria visual de la alerta
     * @param texto contenido que se mostrara
     */
    private static void alerta(Model model, String tipo, String texto) {
        model.addAttribute("tipoMensaje", tipo);
        model.addAttribute("mensaje", texto);
    }

}
