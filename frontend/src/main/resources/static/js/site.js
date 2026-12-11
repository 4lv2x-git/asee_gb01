/**
 * Sincroniza la navegacion y el enlace de cuenta con la sesion del usuario.
 */

/** Inicializa la navegación según el estado de sesión. */
(function () {
    "use strict";

    /**
     * Retira enlaces de navegacion que no deben mostrarse en la pagina actual.
     */
    function removeInapplicableNavigation() {
        document.querySelectorAll(".site-nav [data-auth-link], .site-nav a[href='/recintos.html']").forEach(/** Retira los enlaces que no aplican a esta página. */ function (link) {
            link.remove();
        });
    }

    /**
     * Actualiza el acceso de cuenta y los enlaces visibles segun el rol.
     *
     * @param {?Object} estado Estado autenticado devuelto por la API de sesion.
     */
    function updateAccountLink(estado) {
        const enlace = document.querySelector("#accountLink, [data-account-link]");
        if (!enlace) return;

        if (!estado || !estado.autenticado) {
            enlace.href = "/cuenta";
            enlace.title = "Iniciar sesión o crear cuenta";
            enlace.setAttribute("aria-label", "Iniciar sesión o crear cuenta");
            return;
        }

        const gestor = estado.rol === "admin" || estado.rol === "gestor";
        const proveedor = estado.rol === "proveedor";
        enlace.href = "/perfil";
        enlace.classList.add("account-link--authenticated");
        enlace.title = (gestor ? "Gestor" : estado.rol === "proveedor" ? "Proveedor" : "Cliente")
            + " · " + estado.nombre;
        enlace.setAttribute("aria-label", "Perfil " + (gestor ? "gestor" : estado.rol)
            + " de " + estado.nombre);
        enlace.innerHTML = "";

        const avatar = document.createElement("span");
        avatar.className = "account-link__avatar";
        avatar.setAttribute("aria-hidden", "true");
        avatar.textContent = estado.iniciales || "?";

        const copy = document.createElement("span");
        copy.className = "account-link__copy";
        const name = document.createElement("span");
        name.className = "account-link__name";
        name.textContent = estado.nombre;
        const role = document.createElement("span");
        role.className = "account-link__role";
        role.textContent = gestor ? "Gestor" : proveedor ? "Proveedor" : "Cliente";
        copy.append(name, role);
        enlace.append(avatar, copy);

        const nav = document.querySelector(".site-nav");
        if (nav && (gestor || proveedor) && !nav.querySelector("[data-role-nav-link]")) {
            const roleLink = document.createElement("a");
            roleLink.dataset.roleNavLink = "";
            roleLink.href = gestor ? "/admin" : "/proveedor/productos";
            roleLink.textContent = gestor ? "Panel de gestión" : "Mis productos";
            nav.append(roleLink);
        }

        const recintosHome = document.querySelector("#recintos");
        if (recintosHome && (gestor || proveedor)) {
            recintosHome.hidden = false;
        }
        document.querySelectorAll("[data-provider-only]").forEach(/** Muestra los elementos exclusivos de proveedores según el rol. */ function (element) {
            element.hidden = !proveedor;
        });
        document.querySelectorAll("[data-visitor-only]").forEach(/** Oculta los elementos exclusivos de visitantes al autenticar. */ function (element) {
            element.hidden = Boolean(estado && estado.autenticado);
        });
        if (gestor) {
            document.querySelectorAll("[data-gestor-only]").forEach(/** Muestra los elementos exclusivos de gestión. */ function (element) {
                element.hidden = false;
            });
        }
    }

    removeInapplicableNavigation();
    const sessionReady = window.SubsonicSessionReady || window.fetch("/api/sesion", {
        headers: { Accept: "application/json" },
        credentials: "same-origin",
        cache: "no-store",
    })
        .then(/** Valida la respuesta y obtiene el cuerpo de sesión. */ function (response) {
            if (!response.ok) throw new Error("No se pudo consultar la sesión");
            return response.json();
        })
        .then(/** Actualiza el enlace de cuenta con la sesión consultada. */ function (estado) {
            updateAccountLink(estado);
            return estado;
        })
        .catch(/** Presenta el estado anónimo si falla la consulta de sesión. */ function () {
            updateAccountLink(null);
            return null;
        });
    window.SubsonicSessionReady = sessionReady.then(/** Publica la sesión ya reflejada en la navegación. */ function (estado) {
        updateAccountLink(estado);
        return estado;
    });
})();
