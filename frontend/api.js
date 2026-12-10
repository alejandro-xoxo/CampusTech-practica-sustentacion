import { clearSession, readSession } from "./session.js";

const API_BASE_URL = "http://localhost:8080";
export const SESSION_EXPIRED_EVENT = "campustech:session-expired";

export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.name = "ApiError";
        this.status = status;
    }
}

export async function apiRequest(path, { method = "GET", body, token } = {}) {
    const headers = { "Content-Type": "application/json" };

    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE_URL}${path}`, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    });

    if (!response.ok) {
        const error = await response.json().catch(() => null);
        const message = error?.message ?? `La solicitud falló (HTTP ${response.status}).`;

        if (response.status === 401 && token && readSession()?.token === token) {
            clearSession();
            window.dispatchEvent(new CustomEvent(SESSION_EXPIRED_EVENT, { detail: message }));
        }

        throw new ApiError(response.status, message);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}
