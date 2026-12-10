import { initWorkshops, refreshWorkshops } from "./workshops.js";
import { SESSION_EXPIRED_EVENT } from "./api.js";

let mounted = false;

function mountOrRefresh() {
    if (!mounted) {
        mounted = true;
        initWorkshops("workshops-content");
    } else {
        refreshWorkshops();
    }
}

const workshopsPanel = document.getElementById("workshops");
if (workshopsPanel) {
    new MutationObserver(() => {
        if (!workshopsPanel.hidden) mountOrRefresh();
    }).observe(workshopsPanel, { attributes: true, attributeFilter: ["hidden"] });

    // Al recargar la página con sesión activa el panel ya puede estar visible
    // antes de que el observer se registre: ejecutar de inmediato en ese caso.
    if (!workshopsPanel.hidden) mountOrRefresh();
}

// Resetear cuando el usuario cierra sesión (botón logout o token expirado).
// Así la próxima sesión vuelve a montar el catálogo con el rol correcto.
function resetCatalog() {
    mounted = false;
}

document.getElementById("logout-button")?.addEventListener("click", resetCatalog);
window.addEventListener(SESSION_EXPIRED_EVENT, resetCatalog);
