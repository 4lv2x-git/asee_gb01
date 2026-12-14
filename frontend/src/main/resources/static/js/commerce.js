/**
 * Utilidades compartidas por la tienda y la página de pedidos.
 * Centraliza el acceso al carrito, la autenticación y el formato de datos
 * del Gestor de Inventario y Pedidos.
 */
/** Encapsula e inicializa las utilidades compartidas de comercio. */
(function () {
    const CART_KEY = "subsonic-cart";
    const TOKEN_KEY = "subsonic-token";
    let serverSession = null;
    let checkoutPending = false;
    let checkoutInProgress = false;

    const TYPE_LABELS = {
        entrada: "Entrada",
        pase: "Pase",
        merchandising: "Merchandising"
    };

    const STATUS_LABELS = {
        COMPLETADO: "Completado",
        CANCELACION_SOLICITADA: "Cancelación solicitada",
        CANCELADO: "Cancelado",
        VALIDA: "Válida",
        CANCELADA: "Cancelada"
    };

    /** Convierte la respuesta de sesión en el estado autenticado compartido. */
    window.SubsonicSessionReady = window.fetch("/api/sesion", {
        headers: { Accept: "application/json" },
        credentials: "same-origin",
        cache: "no-store"
    })
        .then(/** Analiza la respuesta solo si la sesión está disponible. */ response => response.ok ? response.json() : null)
        .then(/** Conserva únicamente sesiones autenticadas. */ session => {
            serverSession = session && session.autenticado ? session : null;
            if (serverSession) localStorage.removeItem(TOKEN_KEY);
            return serverSession;
        })
        .catch(/** Trata los fallos de consulta como una sesión no disponible. */ () => null);

    /**
     * Escapa caracteres especiales para insertar texto en marcado HTML.
     * @param {*} value Valor que se convertirá en texto seguro.
     * @returns {string} Texto con caracteres HTML escapados.
     */
    function escapeHtml(value) {
        return String(value ?? "")
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#39;");
    }

    /**
     * Formatea un precio con la configuración regional española.
     * @param {number|string} value Importe que se mostrará.
     * @returns {string} Importe formateado.
     */
    function formatPrice(value) {
        return Number(value || 0).toLocaleString("es-ES", {
            minimumFractionDigits: 0,
            maximumFractionDigits: 2
        });
    }

    /**
     * Formatea una fecha para su presentación.
     * @param {string|Date} value Fecha de entrada.
     * @returns {string} Fecha localizada o aviso de fecha pendiente.
     */
    function formatDate(value) {
        if (!value) return "Fecha por confirmar";
        return new Intl.DateTimeFormat("es-ES", {
            day: "numeric",
            month: "short",
            year: "numeric"
        }).format(new Date(value));
    }

    /**
     * Formatea fecha y hora para su presentación.
     * @param {string|Date} value Fecha y hora de entrada.
     * @returns {string} Fecha localizada o aviso de fecha pendiente.
     */
    function formatDateTime(value) {
        if (!value) return "Fecha por confirmar";
        return new Intl.DateTimeFormat("es-ES", {
            day: "2-digit",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        }).format(new Date(value));
    }

    /**
     * Devuelve la etiqueta visible de un tipo de producto.
     * @param {string} type Tipo recibido del catálogo.
     * @returns {string} Etiqueta localizada.
     */
    function typeLabel(type) {
        return TYPE_LABELS[String(type || "").toLowerCase()] || "Producto";
    }

    /**
     * Devuelve la etiqueta visible de un estado.
     * @param {string} status Estado recibido del servicio.
     * @returns {string} Etiqueta localizada o valor original.
     */
    function statusLabel(status) {
        return STATUS_LABELS[String(status || "").toUpperCase()] || String(status || "Sin estado");
    }

    /**
     * Selecciona la clase CSS de una insignia de estado.
     * @param {string} status Estado recibido del servicio.
     * @returns {string} Clase CSS correspondiente.
     */
    function statusClass(status) {
        const normalized = String(status || "").toUpperCase();
        if (normalized === "COMPLETADO" || normalized === "VALIDA") return "status-badge--ok";
        if (normalized === "CANCELACION_SOLICITADA") return "status-badge--pending";
        return "status-badge--muted";
    }

    /**
     * Recupera un token válido del almacenamiento local.
     * @returns {?string} Token guardado o null.
     */
    function getToken() {
        const token = localStorage.getItem(TOKEN_KEY);
        return token && token !== "undefined" && token !== "null" ? token : null;
    }

    /**
     * Guarda o elimina el token de sesión y actualiza el enlace de cuenta.
     * @param {?string} token Token de acceso, o null para cerrar sesión.
     */
    function setToken(token) {
        if (token) localStorage.setItem(TOKEN_KEY, token);
        else localStorage.removeItem(TOKEN_KEY);
        updateAccountLink();
    }

    /**
     * Decodifica el contenido JSON de un token JWT.
     * @param {string} token Token que se analizará.
     * @returns {?Object} Datos del token o null si no se puede decodificar.
     */
    function decodeJwt(token) {
        try {
            const payload = token.split(".")[1];
            if (!payload) return null;
            const normalized = payload.replaceAll("-", "+").replaceAll("_", "/");
            const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=");
            return JSON.parse(atob(padded));
        } catch (error) {
            return null;
        }
    }

    /**
     * Devuelve el identificador de usuario de la sesión o del token.
     * @returns {?string} Identificador disponible, o null.
     */
    function currentUserId() {
        if (serverSession) return serverSession.id || null;
        const token = getToken();
        if (!token) return null;
        const payload = decodeJwt(token);
        return payload?.sub || token;
    }

    /**
     * Devuelve los datos de usuario disponibles para la sesión actual.
     * @returns {?Object} Datos de usuario o null.
     */
    function currentUser() {
        if (serverSession) return { sub: serverSession.id, rol: serverSession.rol };
        const token = getToken();
        return token ? decodeJwt(token) : null;
    }

    /**
     * Devuelve el rol del usuario actual en minúsculas.
     * @returns {?string} Rol normalizado o null.
     */
    function currentUserRole() {
        const role = currentUser()?.rol;
        return role ? String(role).toLowerCase() : null;
    }

    /**
     * Indica si hay token o sesión autenticada disponible.
     * @returns {boolean} Si existe una sesión activa.
     */
    function isLoggedIn() {
        return Boolean(getToken()) || Boolean(serverSession);
    }

    /**
     * Construye encabezados HTTP con la información de autenticación actual.
     * @param {HeadersInit} extra Encabezados adicionales para la solicitud.
     * @returns {Headers} Encabezados resultantes.
     */
    function authHeaders(extra = {}) {
        const headers = new Headers(extra);
        const token = serverSession ? null : getToken();
        if (token) {
            headers.set("Authorization", `Bearer ${token}`);
            const user = currentUser();
            const userId = user?.sub;
            if (userId) headers.set("X-User-Id", userId);
            if (user?.rol) headers.set("X-User-Role", String(user.rol).toLowerCase());
        }
        return headers;
    }

    /**
     * Extrae un mensaje legible de un cuerpo de error de API.
     * @param {*} data Cuerpo de error recibido.
     * @param {number} status Código HTTP de respuesta.
     * @returns {string} Mensaje de error.
     */
    function errorMessage(data, status) {
        if (!data) return `Error ${status}`;
        if (typeof data === "string") return data;
        const detail = data.detail;
        if (Array.isArray(detail)) {
            const messages = detail
                .map(/** Extrae el mensaje utilizable de cada detalle de error. */ item => item?.msg || item?.message || (typeof item === "string" ? item : null))
                .filter(/** Descarta detalles sin mensaje. */ Boolean);
            if (messages.length) return messages.join(". ");
        }
        if (typeof detail === "string") return detail;
        return data.mensaje || data.message || data.error || `Error ${status}`;
    }

    /**
     * Ejecuta una solicitud y analiza su respuesta JSON o textual.
     * @param {string} path Ruta solicitada.
     * @param {Object} options Opciones de fetch y autenticación.
     * @returns {Promise<*>} Datos devueltos por la API.
     */
    async function api(path, options = {}) {
        const headers = options.auth === false ? new Headers(options.headers || {}) : authHeaders(options.headers || {});
        if (options.body && !headers.has("Content-Type")) {
            headers.set("Content-Type", "application/json");
        }

        const response = await fetch(path, { ...options, headers });
        const text = await response.text();
        let data = null;
        if (text) {
            try {
                data = JSON.parse(text);
            } catch (error) {
                data = text;
            }
        }

        if (!response.ok) {
            const message = errorMessage(data, response.status);
            const error = new Error(message);
            error.status = response.status;
            error.data = data;
            throw error;
        }
        return data;
    }

    /**
     * Lee y normaliza las líneas válidas del carrito local.
     * @returns {Array<Object>} Líneas válidas del carrito.
     */
    function readCart() {
        try {
            const raw = JSON.parse(localStorage.getItem(CART_KEY) || "[]");
            if (!Array.isArray(raw)) return [];
            return raw.map(/** Normaliza cada línea persistida. */ normalizeCartItem).filter(/** Conserva productos y pases reconocibles. */ item => item.productId || item.passId);
        } catch (error) {
            return [];
        }
    }

    /**
     * Uniformiza los campos de una línea del carrito.
     * @param {Object} item Línea de carrito almacenada.
     * @returns {Object} Línea normalizada.
     */
    function normalizeCartItem(item) {
        return {
            ...item,
            productId: item.productId || null,
            passId: item.passId || null,
            name: item.name || item.nombre || "Producto",
            price: Number(item.price ?? item.precio ?? 0),
            quantity: Math.max(1, Number(item.quantity ?? item.cantidad ?? 1)),
            stock: Number.isFinite(Number(item.stock)) ? Number(item.stock) : null
        };
    }

    /**
     * Normaliza y persiste el carrito, y actualiza su indicador.
     * @param {Array<Object>} cart Líneas que se guardarán.
     */
    function writeCart(cart) {
        localStorage.setItem(CART_KEY, JSON.stringify(cart.map(/** Normaliza cada línea antes de persistirla. */ normalizeCartItem)));
        updateCartBadge();
    }

    /**
     * Calcula la suma de unidades del carrito persistido.
     * @returns {number} Cantidad total de unidades.
     */
    function cartCount() {
        return readCart().reduce(/** Suma las unidades de todas las líneas. */ (sum, item) => sum + item.quantity, 0);
    }

    /** Actualiza todos los indicadores de unidades del carrito. */
    function updateCartBadge() {
        document.querySelectorAll("#cartCount").forEach(/** Actualiza el texto de cada indicador del carrito. */ element => {
            element.textContent = cartCount();
        });
    }

    /** Sincroniza los enlaces de cuenta con el estado del token. */
    function updateAccountLink() {
        document.querySelectorAll("[data-account-link]").forEach(/** Actualiza el destino y el texto de cada enlace de cuenta. */ element => {
            if (element.classList.contains("account-link--authenticated")) return;
            element.href = getToken() ? "/perfil" : "/cuenta";
            element.title = getToken() ? "Mi perfil" : "Iniciar sesión";
        });
    }

    /**
     * Muestra un aviso temporal si existe el contenedor correspondiente.
     * @param {string} message Texto del aviso.
     */
    function toast(message) {
        const element = document.querySelector("#toast");
        if (!element) return;
        element.textContent = message;
        element.classList.add("toast--visible");
        window.setTimeout(/** Oculta el aviso al terminar su tiempo de presentación. */ () => element.classList.remove("toast--visible"), 2800);
    }

    /**
     * Abre un modal existente y actualiza su estado accesible.
     * @param {string} id Identificador del modal.
     */
    function openModal(id) {
        const modal = document.querySelector(`#${id}`);
        if (!modal) return;
        modal.classList.add("modal--open");
        modal.setAttribute("aria-hidden", "false");
    }

    /**
     * Cierra un modal existente y actualiza su estado accesible.
     * @param {string} id Identificador del modal.
     */
    function closeModal(id) {
        const modal = document.querySelector(`#${id}`);
        if (!modal) return;
        modal.classList.remove("modal--open");
        modal.setAttribute("aria-hidden", "true");
    }

    /** Conecta los controles de cierre de modal presentes en la página. */
    function initModalCloseButtons() {
        document.querySelectorAll("[data-close-modal]").forEach(/** Registra los botones de cierre disponibles. */ button => {
            button.addEventListener("click", /** Cierra el modal indicado por el botón. */ () => closeModal(button.dataset.closeModal));
        });
    }

    /**
     * Prepara los controles de acceso y su envío asíncrono.
     * @param {?Function} onSuccess Acción opcional tras iniciar sesión.
     */
    function initLoginModal(onSuccess) {
        const form = document.querySelector("#loginForm");
        if (!form) return;

        const toggle = document.querySelector("#togglePassword");
        if (toggle) {
            toggle.addEventListener("click", /** Alterna la visibilidad de la contraseña. */ () => {
                const input = document.querySelector("#loginPassword");
                const image = toggle.querySelector("img");
                input.type = input.type === "password" ? "text" : "password";
                if (image) {
                    image.src = input.type === "password" ? "images/OjoCerrado.png" : "images/OjoAbierto.png";
                }
            });
        }

        form.addEventListener("submit", /** Valida las credenciales e inicia la sesión. */ async event => {
            event.preventDefault();
            const message = document.querySelector("#loginMessage");
            message.textContent = "Conectando...";
            try {
                const result = await api("/api/gateway/auth/login", {
                    method: "POST",
                    auth: false,
                    body: JSON.stringify({
                        correo: document.querySelector("#loginEmail").value,
                        password: document.querySelector("#loginPassword").value
                    })
                });
                setToken(result.accessToken || result.access_token || result.token);
                message.textContent = "Sesión iniciada";
                toast("Sesión iniciada correctamente");
                window.setTimeout(/** Cierra el modal tras mostrar la confirmación. */ () => closeModal("loginModal"), 450);
                if (typeof onSuccess === "function") onSuccess();
            } catch (error) {
                message.textContent = error.message;
            }
        });
    }

    /** Actualiza el encabezado y conecta los botones para abrir el acceso. */
    function initHeader() {
        updateCartBadge();
        updateAccountLink();
        document.querySelectorAll("[data-open-login]").forEach(/** Conecta cada acceso de inicio de sesión. */ button => {
            button.addEventListener("click", /** Abre el diálogo de acceso. */ () => openModal("loginModal"));
        });
    }

    /**
     * Crea el modal compartido del carrito y conecta sus disparadores.
     * @returns {boolean} Si se creó el modal.
     */
    function ensureSharedCartModal() {
        if (document.querySelector("#cartModal")) return false;
        const cartTriggers = document.querySelectorAll("#cartButton, a.cart-button[href='/#cart']");
        if (!cartTriggers.length) return false;

        const modal = document.createElement("div");
        modal.id = "cartModal";
        modal.className = "modal";
        modal.setAttribute("aria-hidden", "true");
        modal.setAttribute("role", "dialog");
        modal.setAttribute("aria-modal", "true");
        modal.setAttribute("aria-labelledby", "cartTitle");
        modal.innerHTML = `
            <div class="modal__backdrop" data-close-shared-cart></div>
            <section class="modal__panel" role="document">
                <header class="modal__header">
                    <div><p class="eyebrow">Tu selección</p><h2 id="cartTitle">Carrito</h2></div>
                    <button class="modal__close" type="button" data-close-shared-cart aria-label="Cerrar">×</button>
                </header>
                <div id="cartItems" class="cart-items"></div>
                <div id="cartSummary">
                    <div class="cart-summary"><span>Total</span><strong id="cartTotal">0 €</strong></div>
                    <p id="cartMessage" class="form-message" aria-live="polite"></p>
                    <button class="btn btn--primary btn--full" id="checkoutButton" type="button">
                        Finalizar compra
                    </button>
                </div>
            </section>
        `;
        document.body.append(modal);

        modal.querySelectorAll("[data-close-shared-cart]").forEach(/** Conecta los controles de cierre del carrito compartido. */ button => {
            button.addEventListener("click", /** Cierra el carrito compartido. */ () => closeModal("cartModal"));
        });
        modal.querySelector("#cartItems").addEventListener("click", updateSharedCartItem);
        cartTriggers.forEach(/** Enlaza cada disparador al modal compartido. */ trigger => {
            if (trigger.dataset.sharedCartBound === "true") return;
            trigger.dataset.sharedCartBound = "true";
            trigger.addEventListener("click", /** Evita la navegación y abre el carrito actualizado. */ event => {
                event.preventDefault();
                renderSharedCart();
                openModal("cartModal");
            });
        });
        return true;
    }

    /** Renderiza el contenido actual del modal compartido del carrito. */
    function renderSharedCart() {
        const modal = document.querySelector("#cartModal");
        if (!modal) return;
        const cart = readCart();
        const items = modal.querySelector("#cartItems");
        const summary = modal.querySelector("#cartSummary");
        const total = cart.reduce(/** Calcula el importe total de las líneas. */ (sum, item) => sum + item.price * item.quantity, 0);
        if (!cart.length) {
            items.innerHTML = '<div class="empty-state empty-state--wide">Tu carrito está vacío.</div>';
            modal.querySelector("#cartTotal").textContent = "0 €";
            summary.hidden = true;
            return;
        }

        summary.hidden = false;
        modal.querySelector("#cartTotal").textContent = `${formatPrice(total)} €`;
        items.innerHTML = cart.map(/** Construye el marcado de una línea del carrito compartido. */ (item, index) => `
            <article class="cart-item">
                <div><strong>${escapeHtml(item.name)}</strong>
                    <span>${escapeHtml(item.eventName || typeLabel(item.tipo || "producto"))}</span></div>
                <div class="cart-item__quantity">
                    <button type="button" data-shared-cart-action="minus" data-index="${index}" aria-label="Reducir cantidad">−</button>
                    <span>${item.quantity}</span>
                    <button type="button" data-shared-cart-action="plus" data-index="${index}" aria-label="Aumentar cantidad">+</button>
                    <button type="button" data-shared-cart-action="remove" data-index="${index}" aria-label="Quitar del carrito">×</button>
                </div>
                <strong>${formatPrice(item.price * item.quantity)} €</strong>
            </article>
        `).join("");
    }

    /**
     * Aplica al carrito la acción elegida en una de sus líneas.
     * @param {MouseEvent} event Evento de interacción con el modal.
     */
    function updateSharedCartItem(event) {
        const button = event.target.closest("[data-shared-cart-action]");
        if (!button) return;
        const cart = readCart();
        const index = Number(button.dataset.index);
        const item = cart[index];
        if (!item) return;

        if (button.dataset.sharedCartAction === "remove") {
            cart.splice(index, 1);
        } else if (button.dataset.sharedCartAction === "plus") {
            const stock = Number(item.stock);
            if (Number.isFinite(stock) && stock > 0 && item.quantity >= stock) {
                toast("No hay más stock disponible de este producto");
                return;
            }
            item.quantity += 1;
        } else {
            item.quantity -= 1;
            if (item.quantity <= 0) cart.splice(index, 1);
        }
        writeCart(cart);
        renderSharedCart();
    }

    /** Crea una vez el modal de pago simulado y conecta sus controles. */
    function ensurePaymentModal() {
        if (document.querySelector("#paymentModal")) return;

        const modal = document.createElement("div");
        modal.id = "paymentModal";
        modal.className = "modal";
        modal.setAttribute("aria-hidden", "true");
        modal.innerHTML = `
            <div class="modal__backdrop" data-close-payment></div>
            <section class="modal__panel modal__panel--payment" role="dialog" aria-modal="true" aria-labelledby="paymentTitle">
                <header class="modal__header">
                    <div>
                        <p class="eyebrow">Método de pago</p>
                        <h2 id="paymentTitle">Finalizar compra</h2>
                    </div>
                    <button class="modal__close" type="button" data-close-payment aria-label="Cerrar">×</button>
                </header>
                <div id="paymentContent">
                    <div id="paymentOrderSummary" class="payment-order-summary"></div>
                    <form id="paymentForm" class="payment-form" autocomplete="off">
                        <fieldset class="payment-methods">
                            <legend>Selecciona un método</legend>
                            <label class="payment-method">
                                <input type="radio" name="paymentMethod" value="mastercard" checked>
                                <span class="payment-method__logo"><img src="/images/mastercard.png" alt="Mastercard"></span>
                                <span>Tarjeta</span>
                            </label>
                            <label class="payment-method">
                                <input type="radio" name="paymentMethod" value="paypal">
                                <span class="payment-method__logo"><img src="/images/paypal.png" alt="PayPal"></span>
                                <span>PayPal</span>
                            </label>
                            <label class="payment-method">
                                <input type="radio" name="paymentMethod" value="applepay">
                                <span class="payment-method__logo"><img src="/images/applepay.png" alt="Apple Pay"></span>
                                <span>Apple Pay</span>
                            </label>
                        </fieldset>
                        <div id="cardPaymentFields" class="payment-card-fields">
                            <label for="paymentCardholder">Titular</label>
                            <input id="paymentCardholder" name="cardholder" type="text" maxlength="80"
                                autocomplete="off" placeholder="Nombre y apellidos" required>
                            <label for="paymentCardNumber">Número de tarjeta</label>
                            <input id="paymentCardNumber" name="cardNumber" type="text" inputmode="numeric"
                                maxlength="23" autocomplete="off" placeholder="0000 0000 0000 0000" required>
                        </div>
                        <p id="paymentMessage" class="form-message" aria-live="polite"></p>
                        <button class="btn btn--primary btn--full" id="confirmPaymentButton" type="submit">
                            Confirmar compra
                        </button>
                        <button class="btn btn--ghost btn--full" type="button" data-close-payment>Volver al carrito</button>
                    </form>
                    <div id="paymentSuccess" class="payment-success" hidden></div>
                </div>
            </section>
        `;
        document.body.append(modal);

        modal.querySelectorAll("[data-close-payment]").forEach(/** Conecta todos los controles de cierre del pago. */ button => {
            button.addEventListener("click", closePaymentModal);
        });
        modal.querySelectorAll('input[name="paymentMethod"]').forEach(/** Actualiza los campos al cambiar el método elegido. */ input => {
            input.addEventListener("change", updatePaymentMethodFields);
        });
        modal.querySelector("#paymentForm").addEventListener("submit", submitSimulatedPayment);
        updatePaymentMethodFields();
    }

    /** Sincroniza los campos y el texto del formulario con el método elegido. */
    function updatePaymentMethodFields() {
        const modal = document.querySelector("#paymentModal");
        if (!modal) return;
        const selected = modal.querySelector('input[name="paymentMethod"]:checked')?.value;
        const cardFields = modal.querySelector("#cardPaymentFields");
        const cardInputs = cardFields.querySelectorAll("input");
        const methodNames = {
            mastercard: "tarjeta",
            paypal: "PayPal",
            applepay: "Apple Pay"
        };
        cardFields.hidden = selected !== "mastercard";
        cardInputs.forEach(/** Requiere los campos de tarjeta solo para ese método de pago. */ input => {
            input.required = selected === "mastercard";
            if (selected !== "mastercard") input.value = "";
        });
        modal.querySelectorAll(".payment-method").forEach(/** Refleja visualmente el método seleccionado. */ option => {
            option.classList.toggle(
                "payment-method--selected",
                option.querySelector('input[name="paymentMethod"]').checked
            );
        });
        modal.querySelector("#confirmPaymentButton").textContent =
            `Confirmar compra con ${methodNames[selected] || "el método seleccionado"}`;
    }

    /** Cierra y reinicia el modal de pago si no hay una compra en curso. */
    function closePaymentModal() {
        if (checkoutInProgress) return;
        const modal = document.querySelector("#paymentModal");
        if (!modal) return;
        closeModal("paymentModal");
        modal.querySelector("#paymentForm").reset();
        modal.querySelector("#paymentForm").hidden = false;
        modal.querySelector("#paymentSuccess").hidden = true;
        modal.querySelector("#paymentMessage").textContent = "";
        updatePaymentMethodFields();
    }

    /** Valida sesión, rol y carrito antes de abrir el formulario de pago. */
    async function startCheckout() {
        await Promise.resolve(window.SubsonicSessionReady);
        const cart = readCart();
        if (!cart.length) {
            toast("El carrito está vacío");
            return;
        }

        if (!isLoggedIn()) {
            checkoutPending = true;
            closeModal("cartModal");
            const loginModal = document.querySelector("#loginModal") ? "loginModal" : "accountModal";
            if (document.querySelector(`#${loginModal}`)) {
                openModal(loginModal);
                toast("Inicia sesión para finalizar la compra");
            } else {
                toast("Inicia sesión para finalizar la compra");
            }
            return;
        }

        const role = currentUserRole();
        if (role && role !== "cliente") {
            toast("La compra está disponible para cuentas de cliente");
            return;
        }

        checkoutPending = false;
        ensurePaymentModal();
        const modal = document.querySelector("#paymentModal");
        const total = cart.reduce(/** Calcula el total que se mostrará antes del pago. */ (sum, item) => sum + item.price * item.quantity, 0);
        modal.querySelector("#paymentOrderSummary").innerHTML = `
            <div class="payment-order-summary__items">
                ${cart.map(/** Construye el resumen de cada línea de compra. */ item => `
                    <div><span>${escapeHtml(item.name)} × ${item.quantity}</span>
                        <strong>${formatPrice(item.price * item.quantity)} €</strong></div>
                `).join("")}
            </div>
            <div class="cart-summary"><span>Total</span><strong>${formatPrice(total)} €</strong></div>
        `;
        modal.querySelector("#paymentForm").hidden = false;
        modal.querySelector("#paymentSuccess").hidden = true;
        modal.querySelector("#paymentMessage").textContent = "";
        openModal("paymentModal");
    }

    /** Reanuda el proceso de compra si quedó pendiente de autenticación. */
    function resumeCheckout() {
        if (!checkoutPending) return;
        checkoutPending = false;
        startCheckout();
    }

    /**
     * Registra el pedido mediante el flujo de pago simulado.
     * @param {SubmitEvent} event Evento de envío del formulario de pago.
     */
    async function submitSimulatedPayment(event) {
        event.preventDefault();
        const modal = document.querySelector("#paymentModal");
        const form = event.currentTarget;
        const message = modal.querySelector("#paymentMessage");
        const button = modal.querySelector("#confirmPaymentButton");
        const method = form.querySelector('input[name="paymentMethod"]:checked')?.value;
        const methodNames = {
            mastercard: "Tarjeta",
            paypal: "PayPal",
            applepay: "Apple Pay"
        };
        const cart = readCart();
        if (!cart.length) {
            message.textContent = "El carrito está vacío.";
            return;
        }

        const lineas = cart.map(/** Adapta cada elemento del carrito al contrato de pedido. */ item => {
            const line = {
                productoId: item.productId || item.passId,
                cantidad: item.quantity
            };
            if (item.eventId) line.eventoId = item.eventId;
            if (item.passId) line.paseId = item.passId;
            else if (item.paseId) line.paseId = item.paseId;
            return line;
        });

        checkoutInProgress = true;
        button.disabled = true;
        message.textContent = "Registrando el pedido...";
        try {
            const order = await api("/api/gateway/orders", {
                method: "POST",
                body: JSON.stringify({ lineas })
            });
            writeCart([]);
            window.dispatchEvent(new CustomEvent("subsonic:cart-updated"));
            closeModal("cartModal");
            form.reset();
            form.hidden = true;
            modal.querySelector("#paymentSuccess").innerHTML = `
                <div class="order-success__icon" aria-hidden="true">✓</div>
                <h3>Compra completada</h3>
                <p>Tu compra se ha realizado con ${escapeHtml(methodNames[method] || "el método seleccionado")}.</p>
                <dl class="order-success__data">
                    <div><dt>Pedido</dt><dd>${escapeHtml(order.id || "Registrado")}</dd></div>
                    <div><dt>Total</dt><dd>${formatPrice(order.importeTotal ?? cart.reduce(/** Calcula el total local si el pedido no devuelve el importe. */ (sum, item) => sum + item.price * item.quantity, 0))} €</dd></div>
                    <div><dt>Estado</dt><dd>${escapeHtml(statusLabel(order.estado))}</dd></div>
                </dl>
                <div class="order-success__actions">
                    <a class="btn btn--primary" href="/pedidos.html">Ver mis pedidos</a>
                    <button class="btn btn--ghost" type="button" data-close-payment>Cerrar</button>
                </div>
            `;
            modal.querySelector("#paymentSuccess").hidden = false;
            modal.querySelector("#paymentSuccess [data-close-payment]")
                    .addEventListener("click", /** Cierra el modal desde la confirmación de compra. */ closePaymentModal);
        } catch (error) {
            message.textContent = error.message || "No se pudo registrar el pedido.";
            form.querySelector("#paymentCardholder").value = "";
            form.querySelector("#paymentCardNumber").value = "";
            if (error.status === 401) {
                checkoutPending = true;
                closeModal("paymentModal");
                const loginModal = document.querySelector("#loginModal") ? "loginModal" : "accountModal";
                if (document.querySelector(`#${loginModal}`)) openModal(loginModal);
            }
        } finally {
            checkoutInProgress = false;
            button.disabled = false;
        }
    }

    /** Inicializa el modal compartido y el botón de finalización de compra. */
    function initCheckout() {
        const sharedCartCreated = ensureSharedCartModal();
        if (sharedCartCreated) renderSharedCart();

        const button = document.querySelector("#checkoutButton");
        if (button && button.dataset.checkoutBound !== "true") {
            button.dataset.checkoutBound = "true";
            ensurePaymentModal();
            button.addEventListener("click", startCheckout);
        }
    }

    window.Subsonic = {
        CART_KEY,
        TOKEN_KEY,
        escapeHtml,
        formatPrice,
        formatDate,
        formatDateTime,
        typeLabel,
        statusLabel,
        statusClass,
        getToken,
        setToken,
        currentUserId,
        currentUser,
        currentUserRole,
        isLoggedIn,
        api,
        readCart,
        writeCart,
        cartCount,
        updateCartBadge,
        updateAccountLink,
        toast,
        openModal,
        closeModal,
        initModalCloseButtons,
        initLoginModal,
        initHeader,
        initCheckout,
        resumeCheckout
    };

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initCheckout, { once: true });
    } else {
        initCheckout();
    }
})();
