const storedToken = localStorage.getItem("subsonic-token");

const state = {
    festivals: [],
    selectedFestival: null,
    cart: JSON.parse(localStorage.getItem("subsonic-cart") || "[]"),
    token: storedToken && storedToken !== "undefined" && storedToken !== "null" ? storedToken : null
};
const { escapeHtml, formatDate } = window.Subsonic;

const assets = [
    "images/riverland.png",
    "images/boombastic.jpg",
    "images/zevra.jpg"
];

/**
 * Solicita datos JSON a una ruta y convierte las respuestas no satisfactorias en errores.
 * @param {string} path Ruta de la API.
 * @returns {Promise<Object|Array>} Cuerpo de la respuesta.
 */
async function api(path) {
    const response = await fetch(path);
    if (!response.ok) {
        throw new Error(`Error ${response.status}`);
    }
    return response.json();
}

/**
 * Carga y presenta los festivales publicados en la página principal.
 * @returns {Promise<void>} Resolución tras actualizar el catálogo.
 */
async function loadFestivals() {
    const grid = document.querySelector("#festivalGrid");
    grid.innerHTML = '<div class="loading-card">Cargando festivales...</div>';

    try {
        const response = await api("/api/gateway/events?page=1&limit=20&estado=publicado");
        const festivals = response.data || [];
        state.festivals = festivals;
        if (!festivals.length) {
            grid.innerHTML = '<div class="empty-state"><strong>No hay festivales publicados</strong><p>Los próximos eventos aparecerán aquí.</p></div>';
            renderGlobe([]);
            return;
        }

        grid.innerHTML = festivals.map(/** Genera la tarjeta de cada festival. */ (festival, index) => `
            <article class="festival-card" id="festival-${festival.id}">
                <div class="festival-card__image">
                    <img src="${escapeHtml(festival.imagenUrl || assets[index % assets.length])}" alt="${escapeHtml(festival.nombre)}">
                    <span>${escapeHtml(festival.estado || "Publicado")}</span>
                </div>
                <div class="festival-card__body">
                    <p>${formatDate(festival.fechaInicio)} · ${escapeHtml(festival.ubicacion?.ciudad || "Ubicación por confirmar")}</p>
                    <h3>${escapeHtml(festival.nombre)}</h3>
                    <p class="festival-card__description">${escapeHtml(festival.descripcion || "")}<br><strong>Artistas:</strong> ${escapeHtml(["Charlotte de Witte · Amelie Lens", "Carl Cox · Nina Kraviz", "Adam Beyer · Boris Brejcha"][index % 3])}</p>
                    <a class="btn btn--ghost btn--full" href="/festivales.html?id=${encodeURIComponent(festival.id)}">Ver festival</a>
                </div>
            </article>
        `).join("");
        renderGlobe(festivals);
    } catch (error) {
        grid.innerHTML = `
            <div class="empty-state empty-state--error">
                <strong>No se pudo cargar el catálogo de festivales</strong>
                <p>Comprueba tu conexión e inténtalo de nuevo.</p>
                <button class="btn btn--ghost" type="button" id="retryFestivals">Reintentar</button>
            </div>
        `;
        document.querySelector("#retryFestivals").addEventListener("click", loadFestivals);
    }
}

/**
 * Carga y presenta el catálogo público de artistas.
 * @returns {Promise<void>} Resolución tras actualizar el catálogo.
 */
async function loadArtists() {
    const grid = document.querySelector("#artistGrid");
    try {
        const artists = await api("/api/gateway/artists");
        if (!Array.isArray(artists)) {
            throw new Error("Respuesta de artistas no válida");
        }
        if (!artists.length) {
            grid.innerHTML = `
                <div class="empty-state empty-state--wide">
                    <strong>Aún no hay artistas publicados</strong>
                    <p>El catálogo aparecerá aquí cuando se publiquen artistas.</p>
                    <a href="/artistas">Ver catálogo de artistas</a>
                </div>
            `;
            return;
        }
        grid.innerHTML = artists.map(/** Construye la ficha enlazada de cada artista. */ artist => {
            const name = artist.nombre || artist.name || "Artista";
            const image = artist.imagen || artist.imageUrl || artist.image || "images/logoPrincipal.png";
            const detailUrl = artist.id
                ? `/artistas/${encodeURIComponent(artist.id)}`
                : "/artistas";
            return `
                <article class="artist-card">
                    <img src="${escapeHtml(image)}" alt="${escapeHtml(name)}">
                    <div>
                        <h3><a href="${escapeHtml(detailUrl)}">${escapeHtml(name)}</a></h3>
                        <p>Artista del festival</p>
                    </div>
                </article>
            `;
        }).join("");
    } catch {
        grid.innerHTML = `
            <div class="empty-state empty-state--error empty-state--wide">
                <strong>No se pudo cargar el catálogo de artistas</strong>
                <p>Comprueba que el servicio de artistas esté disponible.</p>
                <button class="btn btn--ghost" type="button" id="retryArtists">Reintentar</button>
            </div>
        `;
        grid.querySelector("#retryArtists").addEventListener("click", loadArtists);
    }
}

/**
 * Formatea un importe según las convenciones españolas.
 * @param {number|string} value Importe que se va a mostrar.
 * @returns {string} Importe formateado o guion si no es válido.
 */
function formatMoney(value) {
    const amount = Number(value);
    if (!Number.isFinite(amount)) return "—";
    return new Intl.NumberFormat("es-ES", { minimumFractionDigits: 0, maximumFractionDigits: 2 }).format(amount);
}

/**
 * Carga una selección priorizada de espacios para la portada.
 * @returns {Promise<void>} Resolución tras actualizar la vista previa.
 */
async function loadGroundsPreview() {
    const grid = document.querySelector("#groundHomeGrid");
    if (!grid) return;
    grid.innerHTML = '<div class="loading-card loading-card--wide">Cargando espacios...</div>';

    try {
        const grounds = await api("/api/gateway/grounds");
        const list = Array.isArray(grounds) ? grounds : [];
        if (!list.length) {
            grid.innerHTML = `
                <div class="empty-state empty-state--wide">
                    <strong>Aún no hay espacios publicados</strong>
                    <p>Los nuevos espacios aparecerán aquí cuando estén disponibles.</p>
                </div>
            `;
            return;
        }

        const order = { disponible: 0, reservado: 1, ocupado: 2 };
        const priority = /** Asigna prioridad según la disponibilidad del espacio. */ ground => order[String(ground.estado || "").toLowerCase()] ?? 3;
        const preview = [...list]
            .sort(/** Ordena por disponibilidad y, después, por precio. */ (a, b) => priority(a) - priority(b) || Number(a.precio) - Number(b.precio))
            .slice(0, 3);

        grid.innerHTML = preview.map(/** Construye la tarjeta de cada espacio destacado. */ ground => {
            const status = String(ground.estado || "").toLowerCase();
            const services = Array.isArray(ground.servicios_incluidos) ? ground.servicios_incluidos.slice(0, 2) : [];
            return `
                <article class="ground-home-card">
                    <div class="ground-home-card__top">
                        <span class="status-badge ${status === "disponible" ? "status-badge--ok" : status === "reservado" ? "status-badge--pending" : "status-badge--muted"}">
                            ${escapeHtml(ground.estado || "Sin estado")}
                        </span>
                        <span class="ground-home-card__event">Evento ${escapeHtml(ground.evento_id || "—")}</span>
                    </div>
                    <h3>${escapeHtml(ground.tipo || "Espacio")}</h3>
                    <p class="ground-home-card__meta">${escapeHtml(ground.ubicacion || "Ubicación por confirmar")} · ${escapeHtml(ground.dimensiones || "Dimensiones por confirmar")}</p>
                    ${services.length ? `<ul class="ground-services">${services.map(/** Escapa y representa cada servicio. */ service => `<li class="ground-service">${escapeHtml(service)}</li>`).join("")}</ul>` : ""}
                    <div class="ground-home-card__footer">
                        <strong>${escapeHtml(formatMoney(ground.precio))} €</strong>
                        <a class="btn btn--ghost btn--small" href="/recintos.html?id=${encodeURIComponent(ground.id)}">Ver espacio</a>
                    </div>
                </article>
            `;
        }).join("");
    } catch (error) {
        grid.innerHTML = `
            <div class="empty-state empty-state--wide empty-state--error">
                <strong>No se pudo cargar el mapa de espacios</strong>
                <p>Puedes consultar el catálogo completo en la página de recintos.</p>
                <a class="btn btn--ghost" href="/recintos.html">Ir a recintos</a>
            </div>
        `;
    }
}

/**
 * Garantiza que la biblioteca Globe.gl esté disponible antes de usarla.
 * @returns {Promise<void>} Resolución al cargar la biblioteca.
 */
async function ensureGlobeLibrary() {
    if (window.Globe) return;
    await new Promise(/** Carga el script externo y comunica su resultado. */ (resolve, reject) => {
        const script = document.createElement("script");
        script.src = "https://unpkg.com/globe.gl";
        script.async = true;
        script.onload = resolve;
        script.onerror = /** Rechaza la carga cuando falla el recurso externo. */ () => reject(new Error("No se pudo cargar globe.gl"));
        document.head.appendChild(script);
    });
}

/**
 * Representa en el globo los festivales con coordenadas válidas.
 * @param {Array<Object>} festivals Festivales que se mostrarán.
 * @returns {Promise<void>} Resolución tras inicializar o descartar el mapa.
 */
async function renderGlobe(festivals) {
    const globe = document.querySelector("#festivalGlobe");
    if (!globe) return;
    try {
        await ensureGlobeLibrary();
    } catch (error) {
        globe.innerHTML = '<div class="empty-state empty-state--wide empty-state--error"><strong>Mapa no disponible</strong><p>Comprueba tu conexión para cargar globe.gl.</p></div>';
        return;
    }

    const points = festivals
        .filter(/** Conserva los festivales con coordenadas numéricas válidas. */ festival => Number.isFinite(Number(festival.ubicacion?.latitud)) && Number.isFinite(Number(festival.ubicacion?.longitud)))
        .map(/** Adapta cada festival al formato de puntos del globo. */ festival => ({
            lat: Number(festival.ubicacion.latitud),
            lng: Number(festival.ubicacion.longitud),
            name: festival.nombre,
            id: festival.id,
            image: festival.imagenUrl || "images/riverland.png"
        }));

    const pinElement = /** Crea el botón interactivo de un punto geográfico. */ point => {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "festival-globe-pin";
        button.title = point.name;
        button.setAttribute("aria-label", `Ver ${point.name}`);
        button.innerHTML = `<img src="${escapeHtml(point.image)}" alt=""><span class="festival-globe-pin-line"></span><span class="festival-globe-pin-dot"></span>`;
        button.addEventListener("pointerdown", /** Evita que el arrastre del globo capture el puntero del botón. */ event => event.stopPropagation());
        button.addEventListener("mousedown", /** Evita que el arrastre del globo capture el ratón del botón. */ event => event.stopPropagation());
        button.addEventListener("click", /** Navega a la ficha del festival seleccionado. */ () => {
            location.href = `/festivales.html?id=${encodeURIComponent(point.id)}`;
        });
        return button;
    };

    globe.innerHTML = "";
    const globeInstance = window.Globe()(globe)
        .width(Math.max(320, globe.clientWidth || 320))
        .height(Math.max(360, globe.clientHeight || 360))
        .backgroundColor("rgba(0,0,0,0)")
        .globeImageUrl("https://unpkg.com/three-globe/example/img/earth-blue-marble.jpg")
        .bumpImageUrl("https://unpkg.com/three-globe/example/img/earth-topology.png")
        .showAtmosphere(true)
        .atmosphereColor("#55e6ff")
        .atmosphereAltitude(0.15)
        .htmlElementsData(points)
        .htmlLat(/** Obtiene la latitud del punto representado. */ point => point.lat)
        .htmlLng(/** Obtiene la longitud del punto representado. */ point => point.lng)
        .htmlAltitude(/** Sitúa el marcador HTML sobre la superficie del globo. */ () => 0.08)
        .htmlElement(pinElement)
        .pointsData(points)
        .pointLat(/** Obtiene la latitud del punto representado. */ point => point.lat)
        .pointLng(/** Obtiene la longitud del punto representado. */ point => point.lng)
        .pointAltitude(/** Sitúa el punto sobre la superficie del globo. */ () => 0.08)
        .pointRadius(/** Define el radio de los puntos del mapa. */ () => 1.2)
        .pointColor(/** Aplica el color de los puntos del mapa. */ () => "#d8ff3e")
        .onPointClick(/** Abre la ficha del festival seleccionado en el mapa. */ point => {
            location.href = `/festivales.html?id=${encodeURIComponent(point.id)}`;
        });

    const controls = globeInstance.controls();
    controls.autoRotate = true;
    controls.autoRotateSpeed = 0.45;
    controls.enablePan = false;
    controls.minDistance = 180;
    controls.maxDistance = 420;
    globeInstance.pointOfView({ lat: 30, lng: -35, altitude: 2.1 }, 0);
}

/**
 * Añade un producto o pase al carrito y actualiza la interfaz.
 * @param {Object} item Elemento que se incorpora al carrito.
 */
function addToCart(item) {
    const itemKey = item.productId || item.passId;
    const existing = state.cart.find(/** Busca si el artículo ya está en el carrito. */ product => (product.productId || product.passId) === itemKey);
    if (existing) existing.quantity += 1;
    else state.cart.push(item);
    persistCart();
    openModal("cartModal");
    showToast(`${item.name} añadido al carrito`);
}

/**
 * Obtiene el identificador de usuario a partir del token guardado.
 * @returns {?string} Identificador decodificado o token disponible.
 */
function currentUserId() {
    if (!state.token) return null;
    try {
        const payload = state.token.split(".")[1];
        if (!payload) return state.token;
        const normalized = payload.replaceAll("-", "+").replaceAll("_", "/");
        const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=");
        return JSON.parse(atob(padded)).sub || state.token;
    } catch (error) {
        return state.token;
    }
}

/** Ajusta el enlace de cuenta según la sesión almacenada. */
function updateAccountLink() {
    const link = document.querySelector("#accountLink");
    if (link) link.href = state.token ? "/pedidos.html" : "/cuenta";
}

/** Guarda el carrito local y vuelve a representarlo. */
function persistCart() {
    localStorage.setItem("subsonic-cart", JSON.stringify(state.cart));
    renderCart();
}

/** Actualiza el contenido, el total y los controles del carrito. */
function renderCart() {
    const count = state.cart.reduce(/** Suma las unidades de las líneas del carrito. */ (sum, item) => sum + item.quantity, 0);
    document.querySelector("#cartCount").textContent = count;
    const items = document.querySelector("#cartItems");
    if (!state.cart.length) {
        items.innerHTML = '<div class="empty-state empty-state--wide">Tu carrito está vacío.</div>';
    } else {
        items.innerHTML = state.cart.map(/** Construye el marcado de una línea del carrito. */ (item, index) => `
            <article class="cart-item">
                <div>
                    <strong>${escapeHtml(item.name)}</strong>
                    <span>${escapeHtml(item.eventName || item.tipo || "Subsonic Store")}</span>
                </div>
                <div class="cart-item__quantity">
                    <button type="button" data-cart-action="minus" data-index="${index}" aria-label="Reducir cantidad">−</button>
                    <span>${item.quantity}</span>
                    <button type="button" data-cart-action="plus" data-index="${index}" aria-label="Aumentar cantidad">+</button>
                </div>
                <strong>${(item.price * item.quantity).toLocaleString("es-ES")} €</strong>
            </article>
        `).join("");
    }

    document.querySelector("#cartTotal").textContent =
        `${state.cart.reduce(/** Calcula el valor total del carrito. */ (sum, item) => sum + item.price * item.quantity, 0).toLocaleString("es-ES")} €`;

    document.querySelectorAll("[data-cart-action]").forEach(/** Registra los controles de cada línea del carrito. */ button => {
        button.addEventListener("click", /** Actualiza la cantidad o elimina la línea seleccionada. */ () => {
            const index = Number(button.dataset.index);
            if (button.dataset.cartAction === "plus") state.cart[index].quantity += 1;
            else state.cart[index].quantity -= 1;
            if (state.cart[index].quantity <= 0) state.cart.splice(index, 1);
            persistCart();
        });
    });
}

/**
 * Muestra un diálogo modal y actualiza su estado accesible.
 * @param {string} id Identificador del elemento modal.
 */
function openModal(id) {
    const modal = document.querySelector(`#${id}`);
    modal.classList.add("modal--open");
    modal.setAttribute("aria-hidden", "false");
}

/**
 * Oculta un diálogo modal y actualiza su estado accesible.
 * @param {string} id Identificador del elemento modal.
 */
function closeModal(id) {
    const modal = document.querySelector(`#${id}`);
    modal.classList.remove("modal--open");
    modal.setAttribute("aria-hidden", "true");
}

/**
 * Muestra un aviso temporal.
 * @param {string} message Texto del aviso.
 */
function showToast(message) {
    const toast = document.querySelector("#toast");
    toast.textContent = message;
    toast.classList.add("toast--visible");
    window.setTimeout(/** Oculta el aviso tras su tiempo de presentación. */ () => toast.classList.remove("toast--visible"), 2600);
}

/**
 * Envía las credenciales del formulario e inicia la sesión.
 * @param {SubmitEvent} event Evento de envío del formulario.
 * @returns {Promise<void>} Resolución al completar el intento de acceso.
 */
async function login(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const message = document.querySelector("#loginMessage");
    message.textContent = "Conectando...";

    try {
        const response = await fetch("/api/gateway/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                correo: form.email.value,
                password: form.password.value
            })
        });
        const result = await response.json();
        if (!response.ok) throw new Error(result.detail || result.message || "Credenciales incorrectas");
        state.token = result.accessToken || result.access_token || result.token;
        localStorage.setItem("subsonic-token", state.token);
        updateAccountLink();
        message.textContent = "Sesión iniciada";
        window.setTimeout(/** Cierra el diálogo tras confirmar el acceso. */ () => closeModal("accountModal"), 500);
        window.Subsonic.resumeCheckout();
    } catch (error) {
        message.textContent = error.message;
    }
}

document.querySelector("#cartButton").addEventListener("click", /** Sincroniza y abre el carrito. */ () => {
    state.cart = window.Subsonic.readCart();
    renderCart();
    openModal("cartModal");
});
document.querySelector("#loginForm").addEventListener("submit", login);
document.querySelectorAll("[data-close-modal]").forEach(/** Registra los botones de cierre de modal. */ button => {
    button.addEventListener("click", /** Cierra el modal indicado por el control. */ () => closeModal(button.dataset.closeModal));
});
document.querySelector("#togglePassword").addEventListener("click", /** Alterna la visibilidad de la contraseña del formulario. */ event => {
    const password = document.querySelector("#loginPassword");
    const image = event.currentTarget.querySelector("img");
    password.type = password.type === "password" ? "text" : "password";
    image.src = password.type === "password" ? "images/OjoCerrado.png" : "images/OjoAbierto.png";
});

window.addEventListener("subsonic:cart-updated", /** Sincroniza la vista con los cambios compartidos del carrito. */ () => {
    state.cart = window.Subsonic.readCart();
    renderCart();
});
window.Subsonic.initCheckout();
renderCart();
updateAccountLink();
loadFestivals();
loadArtists();
loadGroundsPreview();

if (location.hash === "#cart") openModal("cartModal");
if (location.hash === "#account") openModal("accountModal");
