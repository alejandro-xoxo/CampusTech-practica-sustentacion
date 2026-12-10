import { apiRequest, ApiError } from "./api.js";
import { readSession } from "./session.js";
import { ENROLLMENT_CHANGED_EVENT } from "./enrollments.js";

// ── Helpers de sesión ────────────────────────────────────────────────────────

function getSession() {
    return readSession();
}

function isAdmin() {
    const s = getSession();
    return s?.role === "ADMIN";
}

// ── Estado del módulo ────────────────────────────────────────────────────────

let currentWorkshops = [];

// ── API calls ────────────────────────────────────────────────────────────────

async function fetchWorkshops(status = "", category = "") {
    const session = getSession();
    const params = new URLSearchParams();
    if (status) params.set("status", status);
    if (category) params.set("category", category);
    const query = params.toString() ? `?${params}` : "";
    return apiRequest(`/api/workshops${query}`, { token: session?.token });
}

async function fetchWorkshop(id) {
    const session = getSession();
    return apiRequest(`/api/workshops/${id}`, { token: session?.token });
}

async function createWorkshop(data) {
    const session = getSession();
    return apiRequest("/api/workshops", { method: "POST", body: data, token: session?.token });
}

async function updateWorkshop(id, data) {
    const session = getSession();
    return apiRequest(`/api/workshops/${id}`, { method: "PUT", body: data, token: session?.token });
}

async function patchStatus(id, status) {
    const session = getSession();
    return apiRequest(`/api/workshops/${id}/status`, {
        method: "PATCH",
        body: { status },
        token: session?.token,
    });
}

// ── Renderizado ──────────────────────────────────────────────────────────────

function statusLabel(status) {
    const map = {
        PROGRAMADO: "Programado",
        EN_CURSO: "En curso",
        FINALIZADO: "Finalizado",
        CANCELADO: "Cancelado",
    };
    return map[status] ?? status;
}

function formatDate(iso) {
    return new Date(iso).toLocaleString("es-CO", {
        dateStyle: "medium",
        timeStyle: "short",
    });
}

function esc(value) {
    return String(value).replace(/[&<>"']/g, (c) =>
        ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[c]);
}

function renderCard(w) {
    const admin = isAdmin();
    const noSpots = w.availableSpots <= 0;
    const spotsText = noSpots ? "<strong>Sin cupos</strong>" : esc(w.availableSpots);
    return `
    <article class="workshop-card" data-id="${w.id}" data-available-spots="${w.availableSpots}">
      <header class="workshop-card__header">
        <h3 class="workshop-card__title">${esc(w.title)}</h3>
        <span class="workshop-card__status workshop-card__status--${esc(w.status.toLowerCase())}">${esc(statusLabel(w.status))}</span>
      </header>
      <p class="workshop-card__desc">${esc(w.description)}</p>
      <dl class="workshop-card__meta">
        <dt>Mentor</dt><dd>${esc(w.mentorName)}</dd>
        <dt>Categoría</dt><dd>${esc(w.category)}</dd>
        <dt>Lugar</dt><dd>${esc(w.location || "Por definir")}</dd>
        <dt>Fecha</dt><dd>${esc(formatDate(w.scheduledAt))}</dd>
        <dt>Capacidad</dt><dd>${esc(w.maxCapacity)}</dd>
        <dt>Cupos disponibles</dt><dd>${spotsText}</dd>
      </dl>
      <div class="workshop-card__actions">
        <button class="btn btn--secondary" data-action="detail" data-id="${w.id}">Ver detalle</button>
        ${admin ? `<button class="btn btn--primary" data-action="edit" data-id="${w.id}">Editar</button>` : ""}
        ${admin ? `<button class="btn btn--warning" data-action="status" data-id="${w.id}">Cambiar estado</button>` : ""}
      </div>
    </article>`;
}

function renderCatalog(workshops) {
    const container = document.getElementById("workshops-list");
    if (!container) return;
    if (workshops.length === 0) {
        container.innerHTML = `<p class="workshops__empty">No hay talleres que coincidan con los filtros.</p>`;
        return;
    }
    container.innerHTML = workshops.map(renderCard).join("");
}

function renderDetail(w) {
    const modal = document.getElementById("workshop-modal");
    const body = document.getElementById("workshop-modal-body");
    if (!modal || !body) return;

    body.innerHTML = `
      <h2>${esc(w.title)}</h2>
      <p>${esc(w.description)}</p>
      <dl class="workshop-card__meta">
        <dt>Mentor</dt><dd>${esc(w.mentorName)}</dd>
        <dt>Categoría</dt><dd>${esc(w.category)}</dd>
        <dt>Lugar</dt><dd>${esc(w.location || "Por definir")}</dd>
        <dt>Fecha</dt><dd>${esc(formatDate(w.scheduledAt))}</dd>
        <dt>Capacidad máxima</dt><dd>${esc(w.maxCapacity)}</dd>
        <dt>Cupos disponibles</dt><dd>${esc(w.availableSpots)}</dd>
        <dt>Estado</dt><dd>${esc(statusLabel(w.status))}</dd>
      </dl>`;
    modal.classList.remove("hidden");
}

// ── Formulario crear / editar ────────────────────────────────────────────────

function renderForm(workshop = null) {
    const modal = document.getElementById("workshop-form-modal");
    const form = document.getElementById("workshop-form");
    if (!modal || !form) return;

    form.dataset.id = workshop?.id ?? "";
    form.querySelector("[name=title]").value = workshop?.title ?? "";
    form.querySelector("[name=description]").value = workshop?.description ?? "";
    form.querySelector("[name=mentorName]").value = workshop?.mentorName ?? "";
    form.querySelector("[name=category]").value = workshop?.category ?? "";
    form.querySelector("[name=location]").value = workshop?.location ?? ""; // EJERCICIO 5
    form.querySelector("[name=scheduledAt]").value = workshop?.scheduledAt
        ? workshop.scheduledAt.slice(0, 16)
        : "";
    form.querySelector("[name=maxCapacity]").value = workshop?.maxCapacity ?? "";

    document.getElementById("workshop-form-title").textContent =
        workshop ? "Editar taller" : "Nuevo taller";
    modal.classList.remove("hidden");
}

function renderStatusForm(workshopId, currentStatus) {
    const modal = document.getElementById("status-modal");
    const select = document.getElementById("status-select");
    if (!modal || !select) return;

    modal.dataset.id = workshopId;
    select.value = currentStatus;
    modal.classList.remove("hidden");
}

// ── Carga del catálogo ───────────────────────────────────────────────────────

async function loadCatalog() {
    const status = document.getElementById("filter-status")?.value ?? "";
    const category = document.getElementById("filter-category")?.value ?? "";
    const errorEl = document.getElementById("workshops-error");

    try {
        currentWorkshops = await fetchWorkshops(status, category);
        renderCatalog(currentWorkshops);
        if (errorEl) errorEl.textContent = "";
    } catch (err) {
        if (errorEl) errorEl.textContent = err.message;
    }
}

/**
 * INTEGRACIÓN CON JUAN PABLO:
 * Llama a esta función desde el módulo de inscripciones después de inscribirse
 * o cancelar para refrescar el catálogo con los cupos actualizados.
 *
 * Ejemplo de uso en enrollments.js:
 *   import { refreshWorkshops } from "./workshops.js";
 *   await enrollInWorkshop(workshopId);
 *   await refreshWorkshops();
 */
export async function refreshWorkshops() {
    await loadCatalog();
}

// ── Manejadores de eventos ───────────────────────────────────────────────────

async function handleCardAction(e) {
    const btn = e.target.closest("[data-action]");
    if (!btn) return;

    const id = Number(btn.dataset.id);
    const action = btn.dataset.action;

    if (action === "detail") {
        try {
            const w = await fetchWorkshop(id);
            renderDetail(w);
        } catch (err) {
            showError(err.message);
        }
    }

    if (action === "edit" && isAdmin()) {
        const w = currentWorkshops.find((x) => x.id === id);
        if (w) renderForm(w);
    }

    if (action === "status" && isAdmin()) {
        const w = currentWorkshops.find((x) => x.id === id);
        if (w) renderStatusForm(w.id, w.status);
    }
}

async function handleFormSubmit(e) {
    e.preventDefault();
    const form = e.target;
    const id = form.dataset.id;
    const errorEl = document.getElementById("form-error");

    const data = {
        title: form.querySelector("[name=title]").value.trim(),
        description: form.querySelector("[name=description]").value.trim(),
        mentorName: form.querySelector("[name=mentorName]").value.trim(),
        category: form.querySelector("[name=category]").value.trim(),
        location: form.querySelector("[name=location]").value.trim() || null, // EJERCICIO 5
        scheduledAt: form.querySelector("[name=scheduledAt]").value,
        maxCapacity: Number(form.querySelector("[name=maxCapacity]").value),
    };

    // Validación básica en frontend
    if (!data.title || !data.description || !data.mentorName || !data.category || !data.scheduledAt) {
        if (errorEl) errorEl.textContent = "Todos los campos son obligatorios.";
        return;
    }
    if (data.maxCapacity <= 0) {
        if (errorEl) errorEl.textContent = "La capacidad debe ser mayor a cero.";
        return;
    }
    if (new Date(data.scheduledAt) <= new Date()) {
        if (errorEl) errorEl.textContent = "La fecha debe ser futura.";
        return;
    }

    try {
        if (id) {
            await updateWorkshop(id, data);
        } else {
            await createWorkshop(data);
        }
        closeModal("workshop-form-modal");
        await loadCatalog();
    } catch (err) {
        if (errorEl) errorEl.textContent = err.message;
    }
}

async function handleStatusSubmit(e) {
    e.preventDefault();
    const modal = document.getElementById("status-modal");
    const id = modal.dataset.id;
    const status = document.getElementById("status-select").value;
    const errorEl = document.getElementById("status-error");

    try {
        await patchStatus(id, status);
        closeModal("status-modal");
        await loadCatalog();
    } catch (err) {
        if (errorEl) errorEl.textContent = err.message;
    }
}

// ── Utilidades ───────────────────────────────────────────────────────────────

function closeModal(id) {
    document.getElementById(id)?.classList.add("hidden");
}

function showError(msg) {
    const el = document.getElementById("workshops-error");
    if (el) el.textContent = msg;
}

// ── Inicialización ───────────────────────────────────────────────────────────

export function initWorkshops(containerId = "app") {
    const session = getSession();
    const container = document.getElementById(containerId);
    if (!container) return;

    if (!session) {
        container.innerHTML = `<p>Debes iniciar sesión para ver los talleres.</p>`;
        return;
    }

    renderWorkshopsSection(container);
    bindEvents(container);
    loadCatalog();

    // Refrescar cupos cuando enrollments.js confirma una inscripción o cancelación.
    window.addEventListener(ENROLLMENT_CHANGED_EVENT, loadCatalog);
}

function renderWorkshopsSection(container) {
    const admin = isAdmin();
    container.innerHTML = `
    <section class="workshops">
      <div class="workshops__toolbar">
        <h2 class="workshops__heading">Catálogo de talleres</h2>
        ${admin ? `<button class="btn btn--primary" id="btn-new-workshop">+ Nuevo taller</button>` : ""}
      </div>

      <div class="workshops__filters">
        <select id="filter-status" class="filter-select">
          <option value="">Todos los estados</option>
          <option value="PROGRAMADO">Programado</option>
          <option value="EN_CURSO">En curso</option>
          <option value="FINALIZADO">Finalizado</option>
          <option value="CANCELADO">Cancelado</option>
        </select>
        <input id="filter-category" class="filter-input" type="text" placeholder="Filtrar por categoría…" />
        <button class="btn btn--secondary" id="btn-filter">Filtrar</button>
        <button class="btn btn--ghost" id="btn-clear-filters">Limpiar</button>
      </div>

      <p id="workshops-error" class="error-msg"></p>
      <div id="workshops-list" class="workshops__grid"></div>
    </section>

    <!-- Modal detalle -->
    <div id="workshop-modal" class="modal hidden" role="dialog" aria-modal="true">
      <div class="modal__box">
        <button class="modal__close" data-close="workshop-modal">✕</button>
        <div id="workshop-modal-body"></div>
      </div>
    </div>

    <!-- Modal formulario crear/editar (solo ADMIN) -->
    ${admin ? `
    <div id="workshop-form-modal" class="modal hidden" role="dialog" aria-modal="true">
      <div class="modal__box">
        <button class="modal__close" data-close="workshop-form-modal">✕</button>
        <h2 id="workshop-form-title">Nuevo taller</h2>
        <form id="workshop-form" class="workshop-form" novalidate>
          <label>Título<input name="title" type="text" required maxlength="150" /></label>
          <label>Descripción<textarea name="description" required maxlength="2000"></textarea></label>
          <label>Mentor<input name="mentorName" type="text" required maxlength="120" /></label>
          <label>Categoría<input name="category" type="text" required maxlength="100" /></label>
          <!-- EJERCICIO 5: lugar del taller, opcional -->
          <label>Lugar (opcional)<input name="location" type="text" maxlength="200" placeholder="Salón 3 o enlace de la reunión" /></label>
          <label>Fecha y hora<input name="scheduledAt" type="datetime-local" required /></label>
          <label>Capacidad máxima<input name="maxCapacity" type="number" min="1" required /></label>
          <p id="form-error" class="error-msg"></p>
          <div class="form__actions">
            <button type="submit" class="btn btn--primary">Guardar</button>
            <button type="button" class="btn btn--ghost" data-close="workshop-form-modal">Cancelar</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Modal cambio de estado (solo ADMIN) -->
    <div id="status-modal" class="modal hidden" role="dialog" aria-modal="true">
      <div class="modal__box">
        <button class="modal__close" data-close="status-modal">✕</button>
        <h2>Cambiar estado</h2>
        <form id="status-form" class="workshop-form" novalidate>
          <label>Estado
            <select id="status-select">
              <option value="PROGRAMADO">Programado</option>
              <option value="EN_CURSO">En curso</option>
              <option value="FINALIZADO">Finalizado</option>
              <option value="CANCELADO">Cancelado</option>
            </select>
          </label>
          <p id="status-error" class="error-msg"></p>
          <div class="form__actions">
            <button type="submit" class="btn btn--primary">Confirmar</button>
            <button type="button" class="btn btn--ghost" data-close="status-modal">Cancelar</button>
          </div>
        </form>
      </div>
    </div>` : ""}
  `;
}

function bindEvents(container) {
    // Filtros
    container.querySelector("#btn-filter")?.addEventListener("click", loadCatalog);
    container.querySelector("#btn-clear-filters")?.addEventListener("click", () => {
        container.querySelector("#filter-status").value = "";
        container.querySelector("#filter-category").value = "";
        loadCatalog();
    });

    // Nuevo taller
    container.querySelector("#btn-new-workshop")?.addEventListener("click", () => renderForm());

    // Acciones en tarjetas (delegación)
    container.querySelector("#workshops-list")?.addEventListener("click", handleCardAction);

    // Formulario crear/editar
    container.querySelector("#workshop-form")?.addEventListener("submit", handleFormSubmit);

    // Formulario cambio de estado
    container.querySelector("#status-form")?.addEventListener("submit", handleStatusSubmit);

    // Cerrar modales
    document.addEventListener("click", (e) => {
        const closeId = e.target.dataset.close;
        if (closeId) closeModal(closeId);
    });
}
