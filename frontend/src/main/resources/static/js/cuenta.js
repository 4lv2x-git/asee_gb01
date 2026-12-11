/**
 * Mejoras progresivas de las páginas de cuenta.
 *
 * Muestra u oculta el contenido de los campos de contraseña marcados con
 * `data-password-toggle`. El botón permanece oculto hasta que este script
 * se carga, de modo que sin JavaScript no aparece un control inútil.
 */
(function () {
    "use strict";

    const botones = document.querySelectorAll("[data-password-toggle]");
    const companyInput = document.querySelector("#register-company");

    /**
     * Marca la empresa como obligatoria solo cuando se registra un proveedor.
     */
    function updateProviderCompanyRequirement() {
        if (!companyInput) return;
        const selectedRole = document.querySelector('input[name="rol"]:checked');
        companyInput.required = selectedRole?.value === "proveedor";
    }

    document.querySelectorAll('input[name="rol"]').forEach(/** Conecta los cambios de rol con la validación del campo empresa. */ function (radio) {
        radio.addEventListener("change", updateProviderCompanyRequirement);
    });
    updateProviderCompanyRequirement();

    botones.forEach(/** Configura el control de visibilidad de cada contraseña. */ function (boton) {
        const input = document.getElementById(boton.getAttribute("aria-controls"));
        if (!input) {
            return;
        }

        /**
         * Cambia la visibilidad de la contrasena y actualiza el estado accesible.
         *
         * @param {boolean} visible Indica si el texto debe mostrarse.
         */
        function aplicar(visible) {
            input.type = visible ? "text" : "password";
            boton.setAttribute("aria-pressed", visible ? "true" : "false");
            boton.setAttribute("aria-label", visible ? "Ocultar contraseña" : "Mostrar contraseña");
            boton.textContent = visible ? "Ocultar" : "Mostrar";
        }

        boton.addEventListener("click", /** Invierte la visibilidad actual de la contraseña. */ function () {
            aplicar(input.type === "password");
        });

        boton.hidden = false;
        aplicar(false);
    });
})();
