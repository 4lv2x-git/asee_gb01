const {
    escapeHtml,
    formatPrice,
    typeLabel,
    api,
    readCart,
    writeCart,
    toast,
    openModal,
    closeModal,
    currentUserRole,
    initModalCloseButtons,
    initLoginModal,
    initHeader
} = window.Subsonic;

const state = {
    products: [],
    category: "todos",
    query: "",
    sort: "relevancia",
    ownerFilter: "todos",
    ownProductIds: new Set(),
    cart: readCart(),
    quantities: {}
};

const productImages = {
    entrada: ["images/riverland.png", "images/boombastic.jpg", "images/zevra.jpg"],
    pase: ["images/boombastic.jpg", "images/zevra.jpg", "images/riverland.png"],
    merchandising: ["images/logoPrincipal.png"]
};

/**
 * Selecciona la imagen del producto o una imagen predeterminada por tipo.
 * @param {Object} product Producto que se va a representar.
 * @param {number} index Posición del producto en el catálogo.
 * @returns {string} Ruta de la imagen.
 */
function productImage(product, index) {
    if (product.imagenUrl) return product.imagenUrl;
    const images = productImages[String(product.tipo || "").toLowerCase()] || productImages.entrada;
    return images[index % images.length];
}

/**
 * Indica si el producto es merchandising y necesita estilo de logotipo.
 * @param {Object} product Producto que se comprueba.
 * @returns {boolean} Si pertenece a merchandising.
 */
function isLogoProduct(product) {
    return String(product.tipo || "").toLowerCase() === "merchandising";
}

/**
 * Resume la disponibilidad del producto para la interfaz.
 * @param {number|string} stock Unidades disponibles.
 * @returns {{text: string, className: string}} Etiqueta y clase de disponibilidad.
 */
function stockInfo(stock) {
    const value = Number(stock || 0);
    if (value <= 0) return { text: "Agotado", className: "product-card__stock--out" };
    if (value <= 10) return { text: `Últimas ${value}`, className: "product-card__stock--low" };
    return { text: `${value} disponibles`, className: "" };
}

/**
 * Obtiene la cantidad seleccionada para un producto.
 * @param {string} productId Identificador del producto.
 * @returns {number} Cantidad seleccionada o uno.
 */
function getQuantity(productId) {
    return state.quantities[productId] || 1;
}

/**
 * Guarda y refleja una cantidad limitada al stock del producto.
 * @param {string} productId Identificador del producto.
 * @param {number} quantity Cantidad solicitada.
 * @param {number} max Cantidad máxima disponible.
 */
function setQuantity(productId, quantity, max) {
    state.quantities[productId] = Math.max(1, Math.min(Number(quantity), Math.max(1, Number(max || 1))));
    const element = document.querySelector(`[data-qty="${CSS.escape(productId)}"]`);
    if (element) element.textContent = state.quantities[productId];
}

/** Actualiza las métricas de productos, unidades y tipos. */
function updateStats() {
    const totalStock = state.products.reduce(/** Acumula las unidades disponibles de todos los productos. */ (sum, product) => sum + Number(product.stockDisponible || 0), 0);
    const types = new Set(state.products.map(/** Obtiene el tipo normalizado de cada producto. */ product => String(product.tipo || "").toLowerCase()));
    document.querySelector("#statProducts").textContent = state.products.length;
    document.querySelector("#statStock").textContent = totalStock.toLocaleString("es-ES");
    document.querySelector("#statTypes").textContent = types.size;
}

/**
 * Carga los productos de merchandising y los productos del proveedor actual.
 * @returns {Promise<void>} Resolución tras actualizar el catálogo.
 */
async function loadProducts() {
    const grid = document.querySelector("#productGrid");
    grid.innerHTML = '<div class="loading-card loading-card--wide">Cargando catálogo...</div>';

    try {
        await Promise.resolve(window.SubsonicSessionReady);
        const isProvider = currentUserRole() === "proveedor";
        const ownerFilter = document.querySelector("#storeOwnerFilterWrap");
        ownerFilter.hidden = !isProvider;
        if (!isProvider) state.ownerFilter = "todos";

        const [products, ownProducts] = await Promise.all([
            api("/api/gateway/products?tipo=merchandising"),
            isProvider ? api("/api/gateway/products/mine") : Promise.resolve([])
        ]);
        state.ownProductIds = new Set(
            Array.isArray(ownProducts) ? ownProducts.map(/** Normaliza los identificadores de productos propios. */ product => String(product.id)) : []
        );
        state.products = Array.isArray(products)
            ? products.filter(/** Conserva únicamente el merchandising. */ product => String(product.tipo || "").toLowerCase() === "merchandising")
            : [];
        state.products.forEach(/** Inicializa la cantidad de cada producto. */ product => {
            state.quantities[product.id] = 1;
        });
        updateStats();
        renderProducts();

        const selectedId = new URLSearchParams(location.search).get("producto");
        if (selectedId) openProductDetail(selectedId);
    } catch (error) {
        document.querySelector("#storeCount").textContent = "Catálogo no disponible";
        grid.innerHTML = `
            <div class="empty-state empty-state--wide empty-state--error">
                <strong>No se pudo cargar la tienda</strong>
                <p>Comprueba tu conexión e inténtalo de nuevo.</p>
                <button class="btn btn--ghost" type="button" id="retryProducts">Reintentar</button>
            </div>
        `;
        document.querySelector("#retryProducts").addEventListener("click", loadProducts);
    }
}

/**
 * Filtra y ordena el catálogo según búsqueda, propietario y criterio elegido.
 * @returns {Array<Object>} Productos que coinciden con los criterios.
 */
function filteredProducts() {
    const query = state.query.trim().toLowerCase();
    let products = state.products.filter(/** Aplica el tipo, propietario y búsqueda al catálogo. */ product => {
        const typeMatch = String(product.tipo || "").toLowerCase() === "merchandising";
        const text = `${product.nombre || ""} ${product.descripcion || ""} ${product.empresaProveedor || ""}`.toLowerCase();
        const ownerMatch = state.ownerFilter !== "mios" || state.ownProductIds.has(String(product.id));
        return typeMatch && ownerMatch && (!query || text.includes(query));
    });

    products = [...products].sort(/** Ordena según el criterio seleccionado por el usuario. */ (a, b) => {
        if (state.sort === "precio-asc") return Number(a.precio) - Number(b.precio);
        if (state.sort === "precio-desc") return Number(b.precio) - Number(a.precio);
        if (state.sort === "nombre") return String(a.nombre || "").localeCompare(String(b.nombre || ""), "es");
        return Number(b.stockDisponible || 0) - Number(a.stockDisponible || 0);
    });
    return products;
}

/** Representa el catálogo y enlaza las acciones de cada producto. */
function renderProducts() {
    const grid = document.querySelector("#productGrid");
    const count = document.querySelector("#storeCount");
    const products = filteredProducts();

    count.textContent = products.length
        ? `${products.length} ${products.length === 1 ? "producto" : "productos"} encontrados`
        : "Sin resultados para los filtros seleccionados";

    if (!state.products.length) {
        grid.innerHTML = '<div class="empty-state empty-state--wide"><strong>Catálogo vacío</strong><p>Pronto encontrarás nuevos productos de merchandising.</p></div>';
        return;
    }

    if (!products.length && state.ownerFilter === "mios") {
        grid.innerHTML = '<div class="empty-state empty-state--wide"><strong>Aún no has publicado productos</strong><p>Publica merchandising desde tu área de proveedor para verlo aquí.</p><a class="btn btn--primary" href="/proveedor/productos">Publicar un producto</a></div>';
        return;
    }

    if (!products.length) {
        grid.innerHTML = '<div class="empty-state empty-state--wide"><strong>No hay resultados</strong><p>Prueba con otra búsqueda o cambia de categoría.</p></div>';
        return;
    }

    grid.innerHTML = products.map(/** Construye la tarjeta con precio, stock y acciones. */ (product, index) => {
        const stock = Number(product.stockDisponible || 0);
        const info = stockInfo(stock);
        const quantity = getQuantity(product.id);
        const out = stock <= 0;
        return `
            <article class="product-card ${out ? "product-card--out" : ""}" data-product-card="${escapeHtml(product.id)}">
                <div class="product-card__media ${isLogoProduct(product) ? "product-card__media--logo" : ""}"
                     data-view-product="${escapeHtml(product.id)}" role="button" tabindex="0"
                     aria-label="Ver detalle de ${escapeHtml(product.nombre)}">
                    <img src="${escapeHtml(productImage(product, index))}" alt="${escapeHtml(product.nombre)}">
                    <span class="product-card__type">${escapeHtml(typeLabel(product.tipo))}</span>
                    <span class="product-card__stock ${info.className}">${escapeHtml(info.text)}</span>
                </div>
                <div class="product-card__body">
                    <p class="product-card__eyebrow">${escapeHtml(typeLabel(product.tipo))} · Subsonic Store</p>
                    <h3><button class="product-card__title-button" type="button" data-view-product="${escapeHtml(product.id)}">${escapeHtml(product.nombre)}</button></h3>
                    <p class="product-card__seller">${escapeHtml(product.empresaProveedor || "Empresa no indicada")}</p>
                    <p class="product-card__description">${escapeHtml(product.descripcion || "Producto oficial de Subsonic Festival.")}</p>
                    <div class="product-card__footer">
                        <p class="product-card__price"><strong>${formatPrice(product.precio)}</strong><span>€</span></p>
                        <div class="product-quantity" aria-label="Cantidad de ${escapeHtml(product.nombre)}">
                            <button type="button" data-qty-minus="${escapeHtml(product.id)}" aria-label="Reducir cantidad" ${out ? "disabled" : ""}>−</button>
                            <strong data-qty="${escapeHtml(product.id)}">${quantity}</strong>
                            <button type="button" data-qty-plus="${escapeHtml(product.id)}" aria-label="Aumentar cantidad" ${out ? "disabled" : ""}>+</button>
                        </div>
                    </div>
                    <div class="product-card__actions">
                        <button class="btn btn--ghost btn--small" type="button" data-view-product="${escapeHtml(product.id)}">Ver detalle</button>
                        <button class="btn btn--primary btn--small" type="button"
                                data-add-product="${escapeHtml(product.id)}" ${out ? "disabled" : ""}>
                            ${out ? "Agotado" : "Añadir"}
                        </button>
                    </div>
                </div>
            </article>
        `;
    }).join("");

    document.querySelectorAll("[data-view-product]").forEach(/** Conecta los elementos que abren el detalle. */ element => {
        element.addEventListener("click", /** Abre la ficha del producto elegido. */ () => openProductDetail(element.dataset.viewProduct));
        if (element.getAttribute("role") === "button") {
            element.addEventListener("keydown", /** Permite abrir el detalle desde el teclado. */ event => {
                if (event.key === "Enter" || event.key === " ") {
                    event.preventDefault();
                    openProductDetail(element.dataset.viewProduct);
                }
            });
        }
    });

    document.querySelectorAll("[data-qty-plus]").forEach(/** Conecta los controles para aumentar cantidad. */ button => {
        button.addEventListener("click", /** Aumenta la cantidad dentro del stock disponible. */ () => {
            const product = state.products.find(/** Recupera el producto asociado al control. */ item => item.id === button.dataset.qtyPlus);
            setQuantity(product.id, getQuantity(product.id) + 1, product.stockDisponible);
        });
    });

    document.querySelectorAll("[data-qty-minus]").forEach(/** Conecta los controles para reducir cantidad. */ button => {
        button.addEventListener("click", /** Reduce la cantidad sin superar los límites. */ () => {
            const product = state.products.find(/** Recupera el producto asociado al control. */ item => item.id === button.dataset.qtyMinus);
            setQuantity(product.id, getQuantity(product.id) - 1, product.stockDisponible);
        });
    });

    document.querySelectorAll("[data-add-product]").forEach(/** Conecta los botones de compra del catálogo. */ button => {
        button.addEventListener("click", /** Añade al carrito la cantidad seleccionada. */ () => {
            const product = state.products.find(/** Recupera el producto asociado al botón. */ item => item.id === button.dataset.addProduct);
            addProductToCart(product, getQuantity(product.id));
        });
    });
}

/**
 * Obtiene y abre el detalle de un producto.
 * @param {string} productId Identificador del producto.
 */
async function openProductDetail(productId) {
    try {
        const product = await api(`/api/gateway/products/${encodeURIComponent(productId)}`);
        renderProductDetail(product);
        openModal("productModal");
    } catch (error) {
        toast(error.message || "No se pudo cargar el producto");
    }
}

/**
 * Representa el detalle y las acciones de compra de un producto.
 * @param {Object} product Producto que se mostrará.
 */
function renderProductDetail(product) {
    const stock = Number(product.stockDisponible || 0);
    const info = stockInfo(stock);
    const quantity = getQuantity(product.id);
    document.querySelector("#productModalTitle").textContent = product.nombre;

    document.querySelector("#productDetail").innerHTML = `
        <div class="product-detail__media ${isLogoProduct(product) ? "product-detail__media--logo" : ""}">
            <img src="${escapeHtml(productImage(product, 0))}" alt="${escapeHtml(product.nombre)}">
            <span class="product-card__type">${escapeHtml(typeLabel(product.tipo))}</span>
            <span class="product-card__stock ${info.className}">${escapeHtml(info.text)}</span>
        </div>
        <p class="product-detail__eyebrow">${escapeHtml(typeLabel(product.tipo))} · ${escapeHtml(product.id)}</p>
        <p class="product-detail__seller">Empresa: ${escapeHtml(product.empresaProveedor || "Empresa no indicada")}</p>
        <p class="product-detail__description">${escapeHtml(product.descripcion || "Producto oficial de Subsonic Festival.")}</p>
        <div class="product-detail__row">
            <div class="product-detail__price">
                <span>Precio unitario</span>
                <strong>${formatPrice(product.precio)} €</strong>
            </div>
            <div class="product-detail__stock">
                <span>Stock disponible</span>
                <strong>${stock.toLocaleString("es-ES")} uds.</strong>
            </div>
        </div>
        <div class="product-detail__actions">
            <div class="product-quantity" aria-label="Cantidad">
                <button type="button" data-detail-minus aria-label="Reducir cantidad" ${stock <= 0 ? "disabled" : ""}>−</button>
                <strong data-detail-qty>${quantity}</strong>
                <button type="button" data-detail-plus aria-label="Aumentar cantidad" ${stock <= 0 ? "disabled" : ""}>+</button>
            </div>
            <button class="btn btn--primary" type="button" data-detail-add ${stock <= 0 ? "disabled" : ""}>
                ${stock <= 0 ? "Agotado" : "Añadir al carrito"}
            </button>
        </div>
    `;

    const quantityElement = document.querySelector("[data-detail-qty]");
    document.querySelector("[data-detail-minus]").addEventListener("click", /** Reduce la cantidad del detalle y actualiza su indicador. */ () => {
        setQuantity(product.id, getQuantity(product.id) - 1, stock);
        quantityElement.textContent = getQuantity(product.id);
    });
    document.querySelector("[data-detail-plus]").addEventListener("click", /** Aumenta la cantidad del detalle y actualiza su indicador. */ () => {
        setQuantity(product.id, getQuantity(product.id) + 1, stock);
        quantityElement.textContent = getQuantity(product.id);
    });
    document.querySelector("[data-detail-add]").addEventListener("click", /** Añade el producto y cierra su detalle. */ () => {
        addProductToCart(product, getQuantity(product.id));
        closeModal("productModal");
    });
}

/**
 * Valida el stock y añade o actualiza el producto en el carrito.
 * @param {?Object} product Producto que se va a añadir.
 * @param {number} quantity Cantidad solicitada.
 */
function addProductToCart(product, quantity) {
    if (!product) return;
    const stock = Number(product.stockDisponible || 0);
    if (stock <= 0) {
        toast("Este producto está agotado");
        return;
    }

    const existing = state.cart.find(/** Busca si ya existe una línea para el producto. */ item => item.productId === product.id);
    if (existing) {
        const newQuantity = Math.min(stock, existing.quantity + Number(quantity));
        if (newQuantity === existing.quantity) {
            toast(`No hay más stock disponible de ${product.nombre}`);
            return;
        }
        existing.quantity = newQuantity;
        existing.stock = stock;
    } else {
        state.cart.push({
            productId: product.id,
            name: product.nombre,
            price: Number(product.precio),
            quantity: Math.min(stock, Number(quantity)),
            stock,
            tipo: product.tipo,
            description: product.descripcion
        });
    }

    writeCart(state.cart);
    state.cart = readCart();
    renderCart();
    toast(`${product.nombre} añadido al carrito`);
    openModal("cartModal");
}

/** Representa las líneas del carrito y administra sus cambios de cantidad. */
function renderCart() {
    const items = document.querySelector("#cartItems");
    const summary = document.querySelector("#cartSummary");
    const total = state.cart.reduce(/** Calcula el importe total del carrito. */ (sum, item) => sum + item.price * item.quantity, 0);

    if (!state.cart.length) {
        items.innerHTML = '<div class="empty-state empty-state--wide">Tu carrito está vacío.</div>';
        document.querySelector("#cartTotal").textContent = "0 €";
        summary.hidden = true;
        return;
    }

    summary.hidden = false;
    document.querySelector("#cartTotal").textContent = `${formatPrice(total)} €`;
    document.querySelector("#cartMessage").textContent = "";

    items.innerHTML = state.cart.map(/** Construye el marcado de una línea de compra. */ (item, index) => {
        const fromFestival = !item.productId && item.passId;
        const subtitle = fromFestival
            ? `${item.eventName || "Pase del festival"} · entrada para evento`
            : typeLabel(item.tipo || "producto");
        return `
            <article class="cart-item">
                <div>
                    <strong>${escapeHtml(item.name)}</strong>
                    <span>${escapeHtml(subtitle)}</span>
                </div>
                <div class="cart-item__quantity">
                    <button type="button" data-cart-action="minus" data-index="${index}" aria-label="Reducir cantidad">−</button>
                    <span>${item.quantity}</span>
                    <button type="button" data-cart-action="plus" data-index="${index}" aria-label="Aumentar cantidad">+</button>
                    <button type="button" data-cart-action="remove" data-index="${index}" aria-label="Quitar del carrito">×</button>
                </div>
                <strong>${formatPrice(item.price * item.quantity)} €</strong>
            </article>
        `;
    }).join("");

    document.querySelectorAll("[data-cart-action]").forEach(/** Conecta las acciones disponibles para las líneas. */ button => {
        button.addEventListener("click", /** Modifica la cantidad o elimina la línea seleccionada. */ () => {
            const index = Number(button.dataset.index);
            const item = state.cart[index];
            if (!item) return;
            const max = item.stock && item.stock > 0 ? item.stock : Infinity;

            if (button.dataset.cartAction === "remove") {
                state.cart.splice(index, 1);
                writeCart(state.cart);
                state.cart = readCart();
                renderCart();
                return;
            }

            if (button.dataset.cartAction === "plus") {
                if (item.quantity >= max) {
                    toast("No hay más stock disponible de este producto");
                    return;
                }
                item.quantity += 1;
            } else {
                item.quantity -= 1;
            }

            if (item.quantity <= 0) state.cart.splice(index, 1);
            writeCart(state.cart);
            state.cart = readCart();
            renderCart();
        });
    });
}

/** Registra los filtros, acciones de compra y utilidades compartidas. */
function initEvents() {
    document.querySelector("#storeQuery").addEventListener("input", /** Actualiza la búsqueda mientras se escribe. */ event => {
        state.query = event.target.value;
        renderProducts();
    });

    document.querySelector("#storeSort").addEventListener("change", /** Actualiza el criterio de ordenación. */ event => {
        state.sort = event.target.value;
        renderProducts();
    });

    document.querySelector("#storeOwnerFilter").addEventListener("change", /** Actualiza el filtro de productos propios. */ event => {
        state.ownerFilter = event.target.value;
        renderProducts();
    });

    document.querySelector("#cartButton").addEventListener("click", /** Representa y abre el carrito. */ () => {
        renderCart();
        openModal("cartModal");
    });

    initModalCloseButtons();
    initHeader();
    window.Subsonic.initCheckout();
    initLoginModal(/** Reanuda el pago pendiente tras iniciar sesión. */ () => window.Subsonic.resumeCheckout());
}

window.addEventListener("subsonic:cart-updated", /** Sincroniza el carrito local con las actualizaciones compartidas. */ () => {
    state.cart = readCart();
    renderCart();
    loadProducts();
});

renderCart();
initEvents();
loadProducts();
