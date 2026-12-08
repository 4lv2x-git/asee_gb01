(function () {
    "use strict";

    function removeInapplicableNavigation() {
        document.querySelectorAll(".site-nav [data-auth-link], .site-nav a[href='/recintos.html']").forEach(function (link) {
            link.remove();
        });
    }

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
        document.querySelectorAll("[data-provider-only]").forEach(function (element) {
            element.hidden = !proveedor;
        });
        document.querySelectorAll("[data-visitor-only]").forEach(function (element) {
            element.hidden = Boolean(estado && estado.autenticado);
        });
        if (gestor) {
            document.querySelectorAll("[data-gestor-only]").forEach(function (element) {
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
        .then(function (response) {
            if (!response.ok) throw new Error("No se pudo consultar la sesión");
            return response.json();
        })
        .then(function (estado) {
            updateAccountLink(estado);
            return estado;
        })
        .catch(function () {
            updateAccountLink(null);
            return null;
        });
    window.SubsonicSessionReady = sessionReady.then(function (estado) {
        updateAccountLink(estado);
        return estado;
    });
})();
