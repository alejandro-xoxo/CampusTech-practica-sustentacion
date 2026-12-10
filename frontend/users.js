import { ApiError, apiRequest } from "./api.js";
import { readSession } from "./session.js";

const roleLabels = { ADMIN: "Administrador", USER: "Participante" };
const userForm = document.getElementById("user-form");
const nameInput = document.getElementById("user-name");
const emailInput = document.getElementById("user-email");
const passwordInput = document.getElementById("user-password");
const roleSelect = document.getElementById("user-role");
const userButton = document.getElementById("user-button");
const userError = document.getElementById("user-error");
const userSuccess = document.getElementById("user-success");
// BCrypt only uses the first 72 bytes: "ñ" and accented letters take 2 bytes each.
const MAX_PASSWORD_BYTES = 72;
const textEncoder = new TextEncoder();

function showMessage(element, message) {
    element.textContent = message;
    element.hidden = message === "";
}

function clearMessages() {
    showMessage(userError, "");
    showMessage(userSuccess, "");
    [nameInput, emailInput, passwordInput].forEach((input) => input.removeAttribute("aria-invalid"));
}

function rejectField(input, message) {
    showMessage(userError, message);
    input.setAttribute("aria-invalid", "true");
    input.focus();
}

function validateForm() {
    if (nameInput.value.trim() === "") {
        rejectField(nameInput, "Ingresa el nombre del usuario.");
        return false;
    }
    if (!emailInput.validity.valid) {
        rejectField(emailInput, "Ingresa un correo electrónico válido.");
        return false;
    }
    if (!passwordInput.validity.valid
            || textEncoder.encode(passwordInput.value).length > MAX_PASSWORD_BYTES) {
        rejectField(passwordInput, "La contraseña debe tener entre 8 y 72 caracteres. La ñ y las letras con tilde cuentan como 2.");
        return false;
    }
    return true;
}

/** Clears the form when the session ends or changes; navigation.js decides when the section is visible. */
export function renderUsersPanel(session) {
    if (session?.role !== "ADMIN") {
        userForm.reset();
        clearMessages();
    }
}

userForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (userButton.disabled) {
        return;
    }

    clearMessages();
    if (!validateForm()) {
        return;
    }

    userButton.disabled = true;
    userButton.textContent = "Creando…";

    try {
        const user = await apiRequest("/api/users", {
            method: "POST",
            token: readSession()?.token,
            body: {
                name: nameInput.value.trim(),
                email: emailInput.value.trim(),
                password: passwordInput.value,
                role: roleSelect.value,
            },
        });
        userForm.reset();
        showMessage(userSuccess, `Se creó la cuenta de ${user.name} (${user.email}) como ${roleLabels[user.role]}.`);
    } catch (error) {
        showMessage(userError, error instanceof ApiError ? error.message : "No se pudo crear el usuario. Inténtalo de nuevo.");
    } finally {
        userButton.disabled = false;
        userButton.textContent = "Crear usuario";
    }
});
