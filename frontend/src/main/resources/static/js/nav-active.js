(function () {
    "use strict";

    const aliases = {
        "/artistas.html": "/artistas",
        "/blog.html": "/blog"
    };
    const currentPath = aliases[window.location.pathname]
        || window.location.pathname.replace(/\/+$/, "")
        || "/";

    function isCurrentRoute(targetPath) {
        if (currentPath === targetPath) return true;
        return ["/admin", "/artistas", "/blog", "/proveedor/productos"]
            .some(path => targetPath === path && currentPath.startsWith(path + "/"));
    }

    document.querySelectorAll(".site-nav a[href]").forEach(link => {
        const targetPath = new URL(link.href, window.location.origin).pathname
            .replace(/\/+$/, "")
            || "/";
        if (!isCurrentRoute(targetPath)) return;

        link.classList.add("is-active");
        link.setAttribute("aria-current", "page");
    });
})();
