/*
 * Utilidades compartidas por la tienda y la página de pedidos.
 * Centraliza el acceso al carrito, la autenticación y el formato de datos
 * del Gestor de Inventario y Pedidos.
 */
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

    window.SubsonicSessionReady = window.fetch("/api/sesion", {
        headers: { Accept: "application/json" },
        credentials: "same-origin",
        cache: "no-store"
    })
        .then(response => response.ok ? response.json() : null)
        .then(session => {
            serverSession = session && session.autenticado ? session : null;
            return serverSession;
        })
        .catch(() => null);

    function escapeHtml(value) {
        return String(value ?? "")
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#39;");
    }

    function formatPrice(value) {
        return Number(value || 0).toLocaleString("es-ES", {
            minimumFractionDigits: 0,
            maximumFractionDigits: 2
        });
    }

    function formatDate(value) {
        if (!value) return "Fecha por confirmar";
        return new Intl.DateTimeFormat("es-ES", {
            day: "numeric",
            month: "short",
            year: "numeric"
        }).format(new Date(value));
    }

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

    function typeLabel(type) {
        return TYPE_LABELS[String(type || "").toLowerCase()] || "Producto";
    }

    function statusLabel(status) {
        return STATUS_LABELS[String(status || "").toUpperCase()] || String(status || "Sin estado");
    }

    function statusClass(status) {
        const normalized = String(status || "").toUpperCase();
        if (normalized === "COMPLETADO" || normalized === "VALIDA") return "status-badge--ok";
        if (normalized === "CANCELACION_SOLICITADA") return "status-badge--pending";
        return "status-badge--muted";
    }

    function getToken() {
        const token = localStorage.getItem(TOKEN_KEY);
        return token && token !== "undefined" && token !== "null" ? token : null;
    }

    function setToken(token) {
        if (token) localStorage.setItem(TOKEN_KEY, token);
        else localStorage.removeItem(TOKEN_KEY);
        updateAccountLink();
    }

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

    function currentUserId() {
        const token = getToken();
        if (!token) return serverSession?.id || null;
        const payload = decodeJwt(token);
        return payload?.sub || token;
    }

    function currentUser() {
        const token = getToken();
        return token ? decodeJwt(token) : serverSession
            ? { sub: serverSession.id, rol: serverSession.rol }
            : null;
    }

    function currentUserRole() {
        const role = currentUser()?.rol;
        return role ? String(role).toLowerCase() : null;
    }

    function isLoggedIn() {
        return Boolean(getToken()) || Boolean(serverSession);
    }

    function authHeaders(extra = {}) {
        const headers = new Headers(extra);
        const token = getToken();
        if (token) {
            headers.set("Authorization", `Bearer ${token}`);
            const user = currentUser();
            const userId = user?.sub;
            if (userId) headers.set("X-User-Id", userId);
            if (user?.rol) headers.set("X-User-Role", String(user.rol).toLowerCase());
        }
        return headers;
    }

    function errorMessage(data, status) {
        if (!data) return `Error ${status}`;
        if (typeof data === "string") return data;
        const detail = data.detail;
        if (Array.isArray(detail)) {
            const messages = detail
                .map(item => item?.msg || item?.message || (typeof item === "string" ? item : null))
                .filter(Boolean);
            if (messages.length) return messages.join(". ");
        }
        if (typeof detail === "string") return detail;
        return data.mensaje || data.message || data.error || `Error ${status}`;
    }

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

    function readCart() {
        try {
            const raw = JSON.parse(localStorage.getItem(CART_KEY) || "[]");
            if (!Array.isArray(raw)) return [];
            return raw.map(normalizeCartItem).filter(item => item.productId || item.passId);
        } catch (error) {
            return [];
        }
    }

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

    function writeCart(cart) {
        localStorage.setItem(CART_KEY, JSON.stringify(cart.map(normalizeCartItem)));
        updateCartBadge();
    }

    function cartCount() {
        return readCart().reduce((sum, item) => sum + item.quantity, 0);
    }

    function updateCartBadge() {
        document.querySelectorAll("#cartCount").forEach(element => {
            element.textContent = cartCount();
        });
    }

    function updateAccountLink() {
        document.querySelectorAll("[data-account-link]").forEach(element => {
            if (element.classList.contains("account-link--authenticated")) return;
            element.href = getToken() ? "/perfil" : "/cuenta";
            element.title = getToken() ? "Mi perfil" : "Iniciar sesión";
        });
    }

    function toast(message) {
        const element = document.querySelector("#toast");
        if (!element) return;
        element.textContent = message;
        element.classList.add("toast--visible");
        window.setTimeout(() => element.classList.remove("toast--visible"), 2800);
    }

    function openModal(id) {
        const modal = document.querySelector(`#${id}`);
        if (!modal) return;
        modal.classList.add("modal--open");
        modal.setAttribute("aria-hidden", "false");
    }

    function closeModal(id) {
        const modal = document.querySelector(`#${id}`);
        if (!modal) return;
        modal.classList.remove("modal--open");
        modal.setAttribute("aria-hidden", "true");
    }

    function initModalCloseButtons() {
        document.querySelectorAll("[data-close-modal]").forEach(button => {
            button.addEventListener("click", () => closeModal(button.dataset.closeModal));
        });
    }

    function initLoginModal(onSuccess) {
        const form = document.querySelector("#loginForm");
        if (!form) return;

        const toggle = document.querySelector("#togglePassword");
        if (toggle) {
            toggle.addEventListener("click", () => {
                const input = document.querySelector("#loginPassword");
                const image = toggle.querySelector("img");
                input.type = input.type === "password" ? "text" : "password";
                if (image) {
                    image.src = input.type === "password" ? "images/OjoCerrado.png" : "images/OjoAbierto.png";
                }
            });
        }

        form.addEventListener("submit", async event => {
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
                window.setTimeout(() => closeModal("loginModal"), 450);
                if (typeof onSuccess === "function") onSuccess();
            } catch (error) {
                message.textContent = error.message;
            }
        });
    }

    function initHeader() {
        updateCartBadge();
        updateAccountLink();
        document.querySelectorAll("[data-open-login]").forEach(button => {
            button.addEventListener("click", () => openModal("loginModal"));
        });
    }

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

        modal.querySelectorAll("[data-close-shared-cart]").forEach(button => {
            button.addEventListener("click", () => closeModal("cartModal"));
        });
        modal.querySelector("#cartItems").addEventListener("click", updateSharedCartItem);
        cartTriggers.forEach(trigger => {
            if (trigger.dataset.sharedCartBound === "true") return;
            trigger.dataset.sharedCartBound = "true";
            trigger.addEventListener("click", event => {
                event.preventDefault();
                renderSharedCart();
                openModal("cartModal");
            });
        });
        return true;
    }

    function renderSharedCart() {
        const modal = document.querySelector("#cartModal");
        if (!modal) return;
        const cart = readCart();
        const items = modal.querySelector("#cartItems");
        const summary = modal.querySelector("#cartSummary");
        const total = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
        if (!cart.length) {
            items.innerHTML = '<div class="empty-state empty-state--wide">Tu carrito está vacío.</div>';
            modal.querySelector("#cartTotal").textContent = "0 €";
            summary.hidden = true;
            return;
        }

        summary.hidden = false;
        modal.querySelector("#cartTotal").textContent = `${formatPrice(total)} €`;
        items.innerHTML = cart.map((item, index) => `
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

        modal.querySelectorAll("[data-close-payment]").forEach(button => {
            button.addEventListener("click", closePaymentModal);
        });
        modal.querySelectorAll('input[name="paymentMethod"]').forEach(input => {
            input.addEventListener("change", updatePaymentMethodFields);
        });
        modal.querySelector("#paymentForm").addEventListener("submit", submitSimulatedPayment);
        updatePaymentMethodFields();
    }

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
        cardInputs.forEach(input => {
            input.required = selected === "mastercard";
            if (selected !== "mastercard") input.value = "";
        });
        modal.querySelectorAll(".payment-method").forEach(option => {
            option.classList.toggle(
                "payment-method--selected",
                option.querySelector('input[name="paymentMethod"]').checked
            );
        });
        modal.querySelector("#confirmPaymentButton").textContent =
            `Confirmar compra con ${methodNames[selected] || "el método seleccionado"}`;
    }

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
        const total = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
        modal.querySelector("#paymentOrderSummary").innerHTML = `
            <div class="payment-order-summary__items">
                ${cart.map(item => `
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

    function resumeCheckout() {
        if (!checkoutPending) return;
        checkoutPending = false;
        startCheckout();
    }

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

        const lineas = cart.map(item => {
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
                    <div><dt>Total</dt><dd>${formatPrice(order.importeTotal ?? cart.reduce((sum, item) => sum + item.price * item.quantity, 0))} €</dd></div>
                    <div><dt>Estado</dt><dd>${escapeHtml(statusLabel(order.estado))}</dd></div>
                </dl>
                <div class="order-success__actions">
                    <a class="btn btn--primary" href="/pedidos.html">Ver mis pedidos</a>
                    <button class="btn btn--ghost" type="button" data-close-payment>Cerrar</button>
                </div>
            `;
            modal.querySelector("#paymentSuccess").hidden = false;
            modal.querySelector("#paymentSuccess [data-close-payment]")
                .addEventListener("click", closePaymentModal);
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
