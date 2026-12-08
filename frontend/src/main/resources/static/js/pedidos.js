const {
    escapeHtml,
    formatPrice,
    formatDateTime,
    statusLabel,
    statusClass,
    api,
    isLoggedIn,
    setToken,
    toast,
    openModal,
    closeModal,
    initModalCloseButtons,
    initLoginModal,
    initHeader
} = window.Subsonic;

const state = {
    orders: [],
    filter: "todos"
};

/** Muestra el aviso de acceso requerido y reinicia las métricas de pedidos. */
function showLoginPrompt() {
    document.querySelector("#statOrders").textContent = "—";
    document.querySelector("#statSpent").textContent = "—";
    document.querySelector("#statEntries").textContent = "—";
    document.querySelector("#ordersGrid").innerHTML = `
        <div class="empty-state empty-state--wide login-prompt">
            <strong>Inicia sesión para ver tus pedidos</strong>
            <p>El historial de compras se consulta con tu cuenta de cliente. Tus entradas y solicitudes de cancelación aparecerán aquí.</p>
            <div class="login-prompt__actions">
                <button class="btn btn--primary" type="button" data-open-login>Iniciar sesión</button>
                <a class="btn btn--ghost" href="/tienda.html">Ir a la tienda</a>
            </div>
        </div>
    `;
    document.querySelectorAll("[data-open-login]").forEach(/** Conecta los controles de acceso visibles. */ button => {
        button.addEventListener("click", /** Abre el modal de inicio de sesión. */ () => openModal("loginModal"));
    });
}

/** Actualiza el número de pedidos, gasto acumulado y entradas. */
function updateStats() {
    const totalSpent = state.orders.reduce(/** Acumula el importe de todos los pedidos. */ (sum, order) => sum + Number(order.importeTotal || 0), 0);
    const totalEntries = state.orders.reduce(/** Cuenta las entradas asociadas a cada pedido. */ (sum, order) => sum + (order.entradas?.length || 0), 0);
    document.querySelector("#statOrders").textContent = state.orders.length;
    document.querySelector("#statSpent").textContent = `${formatPrice(totalSpent)} €`;
    document.querySelector("#statEntries").textContent = totalEntries;
}

/**
 * Carga el historial de pedidos de la sesión activa.
 * @returns {Promise<void>} Resolución tras actualizar el historial.
 */
async function loadOrders() {
    await Promise.resolve(window.SubsonicSessionReady);
    if (!isLoggedIn()) {
        state.orders = [];
        showLoginPrompt();
        return;
    }

    const grid = document.querySelector("#ordersGrid");
    grid.innerHTML = '<div class="loading-card loading-card--wide">Cargando pedidos...</div>';

    try {
        const orders = await api("/api/gateway/orders");
        state.orders = Array.isArray(orders) ? orders : [];
        updateStats();
        renderOrders();
    } catch (error) {
        if (error.status === 401) {
            setToken(null);
            showLoginPrompt();
            return;
        }
        grid.innerHTML = `
            <div class="empty-state empty-state--wide empty-state--error">
                <strong>No se pudo cargar el historial</strong>
                <p>Comprueba tu conexión e inténtalo de nuevo más tarde.</p>
                <button class="btn btn--ghost" type="button" id="retryOrders">Reintentar</button>
            </div>
        `;
        document.querySelector("#retryOrders").addEventListener("click", loadOrders);
    }
}

/**
 * Devuelve los pedidos que coinciden con el filtro seleccionado.
 * @returns {Array<Object>} Pedidos filtrados.
 */
function filteredOrders() {
    if (state.filter === "todos") return state.orders;
    return state.orders.filter(/** Conserva los pedidos del estado seleccionado. */ order => String(order.estado || "").toUpperCase() === state.filter);
}

/** Representa los pedidos filtrados y conecta sus acciones. */
function renderOrders() {
    const grid = document.querySelector("#ordersGrid");
    const orders = filteredOrders();

    if (!state.orders.length) {
        grid.innerHTML = `
            <div class="empty-state empty-state--wide">
                <strong>Todavía no hay pedidos</strong>
                <p>Cuando finalices una compra en la tienda, aparecerá aquí con sus entradas asociadas.</p>
                <a class="btn btn--primary" href="/tienda.html">Explorar la tienda</a>
            </div>
        `;
        return;
    }

    if (!orders.length) {
        grid.innerHTML = '<div class="empty-state empty-state--wide"><strong>No hay pedidos con ese estado</strong><p>Prueba con otro filtro.</p></div>';
        return;
    }

    grid.innerHTML = orders.map(/** Genera la tarjeta y las acciones del pedido. */ order => {
        const lines = order.lineas || [];
        const entries = order.entradas || [];
        const canCancel = String(order.estado || "").toUpperCase() === "COMPLETADO";
        return `
            <article class="order-card" data-order-card="${escapeHtml(order.id)}">
                <header class="order-card__head">
                    <div>
                        <p class="order-card__id">${escapeHtml(order.id)}</p>
                        <p class="order-card__date">${formatDateTime(order.fechaCompra)} · ${lines.length} ${lines.length === 1 ? "línea" : "líneas"}${entries.length ? ` · ${entries.length} ${entries.length === 1 ? "entrada" : "entradas"}` : ""}</p>
                    </div>
                    <span class="status-badge ${statusClass(order.estado)}">${escapeHtml(statusLabel(order.estado))}</span>
                </header>

                <div class="order-card__lines">
                    ${lines.slice(0, 4).map(/** Representa cada una de las primeras líneas del pedido. */ line => `
                        <div class="order-line">
                            <strong>${escapeHtml(line.nombreProducto || line.productoId)}</strong>
                            <span>${line.cantidad} × ${formatPrice(line.precioUnitario)} €</span>
                        </div>
                    `).join("")}
                    ${lines.length > 4 ? `<p class="order-card__more">+ ${lines.length - 4} líneas más</p>` : ""}
                </div>

                <footer class="order-card__foot">
                    <div class="order-card__total">
                        <span>Total</span>
                        <strong>${formatPrice(order.importeTotal)} €</strong>
                    </div>
                    <div class="order-card__actions">
                        <button class="btn btn--ghost btn--small" type="button" data-view-order="${escapeHtml(order.id)}">Ver detalle</button>
                        ${canCancel ? `<button class="btn btn--ghost btn--small btn--danger" type="button" data-cancel-order="${escapeHtml(order.id)}">Solicitar cancelación</button>` : ""}
                    </div>
                </footer>
            </article>
        `;
    }).join("");

    document.querySelectorAll("[data-view-order]").forEach(/** Conecta los botones de detalle. */ button => {
        button.addEventListener("click", /** Abre el pedido indicado. */ () => openOrder(button.dataset.viewOrder));
    });
    document.querySelectorAll("[data-cancel-order]").forEach(/** Conecta las acciones de cancelación de pedido. */ button => {
        button.addEventListener("click", /** Solicita cancelar el pedido indicado. */ () => cancelOrder(button.dataset.cancelOrder));
    });
}

/**
 * Recupera y muestra el detalle de un pedido.
 * @param {string} orderId Identificador del pedido.
 */
async function openOrder(orderId) {
    try {
        const order = await api(`/api/gateway/orders/${encodeURIComponent(orderId)}`);
        renderOrderDetail(order);
        openModal("orderModal");
    } catch (error) {
        toast(error.message || "No se pudo cargar el pedido");
    }
}

/**
 * Representa las líneas y entradas de un pedido en el modal.
 * @param {Object} order Pedido que se mostrará.
 */
function renderOrderDetail(order) {
    const lines = order.lineas || [];
    const entries = order.entradas || [];
    const canCancel = String(order.estado || "").toUpperCase() === "COMPLETADO";
    document.querySelector("#orderModalTitle").textContent = order.id;

    document.querySelector("#orderDetail").innerHTML = `
        <div class="order-detail__head">
            <div>
                <span class="status-badge ${statusClass(order.estado)}">${escapeHtml(statusLabel(order.estado))}</span>
                <p class="order-detail__date">${formatDateTime(order.fechaCompra)}</p>
            </div>
            <div class="order-detail__total">
                <span>Importe total</span>
                <strong>${formatPrice(order.importeTotal)} €</strong>
            </div>
        </div>

        <section class="order-detail__section">
            <h3>Productos</h3>
            <div class="order-detail__lines">
                ${lines.map(/** Construye el detalle de cada línea del pedido. */ line => `
                    <div class="order-detail__line">
                        <div>
                            <strong>${escapeHtml(line.nombreProducto || line.productoId)}</strong>
                            <span>${escapeHtml(line.productoId)}${line.eventoId ? ` · Evento ${escapeHtml(line.eventoId)}` : ""}</span>
                        </div>
                        <span>${line.cantidad} uds.</span>
                        <strong>${formatPrice(line.subtotal)} €</strong>
                    </div>
                `).join("")}
            </div>
        </section>

        ${entries.length ? `
            <section class="order-detail__section">
                <h3>Entradas y pases</h3>
                <p class="order-detail__hint">Cada unidad de entrada o pase genera un título independiente. Puedes solicitar la cancelación de una entrada concreta.</p>
                <div class="entry-list">
                    ${entries.map(/** Representa cada entrada y sus acciones disponibles. */ entry => `
                        <article class="entry-item">
                            <div>
                                <strong>${escapeHtml(entry.id)}</strong>
                                <span>${escapeHtml(lines.find(/** Busca la línea de producto asociada a la entrada. */ line => line.productoId === entry.productoId)?.nombreProducto || entry.productoId)}</span>
                            </div>
                            <div class="entry-item__actions">
                                <span class="status-badge ${statusClass(entry.estado)}">${escapeHtml(statusLabel(entry.estado))}</span>
                                ${String(entry.estado || "").toUpperCase() === "VALIDA"
                                    ? `<button class="btn btn--ghost btn--small btn--danger" type="button" data-cancel-entry="${escapeHtml(entry.id)}" data-order="${escapeHtml(order.id)}">Cancelar</button>`
                                    : ""}
                            </div>
                        </article>
                    `).join("")}
                </div>
            </section>
        ` : ""}

        ${canCancel ? `
            <div class="order-detail__actions">
                <button class="btn btn--ghost btn--danger btn--full" type="button" data-cancel-order="${escapeHtml(order.id)}">Solicitar cancelación del pedido</button>
                <p>La solicitud quedará registrada y podrás consultar su estado desde esta página.</p>
            </div>
        ` : ""}
    `;

    const cancelButton = document.querySelector("#orderDetail [data-cancel-order]");
    if (cancelButton) {
        cancelButton.addEventListener("click", /** Solicita cancelar el pedido actual. */ () => cancelOrder(order.id));
    }
    document.querySelectorAll("#orderDetail [data-cancel-entry]").forEach(/** Conecta las acciones de cancelación de entradas. */ button => {
        button.addEventListener("click", /** Solicita cancelar la entrada indicada. */ () => cancelEntry(button.dataset.cancelEntry, button.dataset.order));
    });
}

/**
 * Solicita la cancelación del pedido y actualiza la vista.
 * @param {string} orderId Identificador del pedido.
 */
async function cancelOrder(orderId) {
    if (!window.confirm("¿Quieres solicitar la cancelación de este pedido?")) return;
    try {
        const order = await api(`/api/gateway/orders/${encodeURIComponent(orderId)}/cancel`, { method: "POST" });
        toast("Solicitud de cancelación registrada");
        renderOrderDetail(order);
        loadOrders();
    } catch (error) {
        toast(error.message || "No se pudo solicitar la cancelación");
    }
}

/**
 * Solicita la cancelación de una entrada concreta.
 * @param {string} entryId Identificador de la entrada.
 * @param {string} orderId Identificador del pedido asociado.
 */
async function cancelEntry(entryId, orderId) {
    if (!window.confirm("¿Quieres solicitar la cancelación de esta entrada?")) return;
    try {
        await api(`/api/gateway/entries/${encodeURIComponent(entryId)}/cancel`, { method: "POST" });
        toast("Solicitud de cancelación de la entrada registrada");
        await openOrder(orderId);
        loadOrders();
    } catch (error) {
        toast(error.message || "No se pudo cancelar la entrada");
    }
}

/** Registra los filtros, botones y comportamientos compartidos de pedidos. */
function initEvents() {
    document.querySelector("#orderFilters").addEventListener("click", /** Actualiza el filtro al seleccionar un estado. */ event => {
        const button = event.target.closest("[data-order-filter]");
        if (!button) return;
        state.filter = button.dataset.orderFilter;
        document.querySelectorAll("#orderFilters [data-order-filter]").forEach(/** Actualiza el estado visual de los filtros. */ candidate => {
            candidate.classList.toggle("active", candidate === button);
        });
        renderOrders();
    });

    document.querySelector("#refreshOrders").addEventListener("click", /** Vuelve a cargar los pedidos. */ loadOrders);
    document.querySelector("#cartButton").addEventListener("click", /** Navega a la tienda desde el acceso al carrito. */ () => {
        window.location.href = "/tienda.html";
    });

    initModalCloseButtons();
    initHeader();
    initLoginModal(loadOrders);
}

initEvents();
loadOrders();
