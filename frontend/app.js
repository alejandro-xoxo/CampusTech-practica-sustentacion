import { ApiError, apiRequest, SESSION_EXPIRED_EVENT } from "./api.js";
import { renderEnrollmentsPanel } from "./enrollments.js";
import { renderNavigation } from "./navigation.js";
import { clearSession, readSession, saveSession } from "./session.js";
import { renderUsersPanel } from "./users.js";

const roleLabels = { ADMIN: "Administrador", USER: "Participante" };
const app = document.getElementById("app");
const loginView = document.getElementById("login-view");
const loginForm = document.getElementById("login-form");
const emailInput = document.getElementById("email");
const passwordInput = document.getElementById("password");
const loginButton = document.getElementById("login-button");
const loginError = document.getElementById("login-error");
const sessionView = document.getElementById("session-view");
const sessionTitle = document.getElementById("session-title");
const sessionName = document.getElementById("session-name");
const sessionRole = document.getElementById("session-role");
const logoutButton = document.getElementById("logout-button");

function renderSession(session) {
    app.classList.toggle("session-active", session !== null);
    loginView.hidden = session !== null;
    sessionView.hidden = session === null;
    sessionName.textContent = session?.name ?? "";
    sessionRole.textContent = session ? roleLabels[session.role] : "";
    renderNavigation(session?.role);
    renderUsersPanel(session);
    renderEnrollmentsPanel(session);
}

function showLoginError(message) {
    loginError.textContent = message;
    loginError.hidden = message === "";
}

function returnToLogin(message = "") {
    loginForm.reset();
    emailInput.removeAttribute("aria-invalid");
    passwordInput.removeAttribute("aria-invalid");
    renderSession(null);
    showLoginError(message);
    emailInput.focus();
}

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (loginButton.disabled) {
        return;
    }

    showLoginError("");
    emailInput.removeAttribute("aria-invalid");
    passwordInput.removeAttribute("aria-invalid");

    if (!emailInput.validity.valid) {
        showLoginError("Ingresa un correo electrónico válido.");
        emailInput.setAttribute("aria-invalid", "true");
        emailInput.focus();
        return;
    }
    if (!passwordInput.validity.valid) {
        showLoginError("Ingresa tu contraseña.");
        passwordInput.setAttribute("aria-invalid", "true");
        passwordInput.focus();
        return;
    }

    loginButton.disabled = true;
    loginButton.textContent = "Ingresando…";

    try {
        const response = await apiRequest("/api/auth/login", {
            method: "POST",
            body: { email: emailInput.value.trim(), password: passwordInput.value },
        });
        const session = saveSession(response);
        loginForm.reset();
        renderSession(session);
        sessionTitle.focus();
    } catch (error) {
        showLoginError(error instanceof ApiError ? error.message : "No se pudo iniciar sesión. Inténtalo de nuevo.");
    } finally {
        loginButton.disabled = false;
        loginButton.textContent = "Ingresar";
    }
});

logoutButton.addEventListener("click", () => {
    clearSession();
    returnToLogin();
});

window.addEventListener(SESSION_EXPIRED_EVENT, (event) => returnToLogin(event.detail));
window.addEventListener("hashchange", () => renderNavigation(readSession()?.role));

renderSession(readSession());
