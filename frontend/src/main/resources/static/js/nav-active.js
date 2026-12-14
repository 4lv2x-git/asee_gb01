/**
 * Marca como activa la opcion de navegacion que corresponde a la ruta actual.
 */

/** Inicializa la detección de la ruta y los enlaces activos. */
(function () {
    "use strict";

    const aliases = {
        "/artistas.html": "/artistas",
        "/blog.html": "/blog"
    };
    const currentPath = aliases[window.location.pathname]
        || window.location.pathname.replace(/\/+$/, "")
        || "/";

    /**
     * Comprueba si una ruta coincide con la pagina actual o una ruta anidada.
     *
     * @param {string} targetPath Ruta del enlace de navegacion.
     * @returns {boolean} Si el enlace debe resaltarse como activo.
     */
    function isCurrentRoute(targetPath) {
        if (currentPath === targetPath) return true;
        return ["/admin", "/artistas", "/blog", "/proveedor/productos"]
            .some(/** Comprueba si la ruta actual pertenece al área indicada. */ path => targetPath === path && currentPath.startsWith(path + "/"));
    }

    document.querySelectorAll(".site-nav a[href]").forEach(/** Comprueba y marca cada enlace de navegación. */ link => {
        const targetPath = new URL(link.href, window.location.origin).pathname
            .replace(/\/+$/, "")
            || "/";
        if (!isCurrentRoute(targetPath)) return;

        link.classList.add("is-active");
        link.setAttribute("aria-current", "page");
    });
})();
