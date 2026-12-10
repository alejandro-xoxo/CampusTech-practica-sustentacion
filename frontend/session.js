const SESSION_STORAGE_KEY = "campustech.session";

function isValidSession(session) {
    return typeof session?.token === "string" && session.token.trim() !== ""
        && typeof session.name === "string" && session.name.trim() !== ""
        && typeof session.email === "string" && session.email.trim() !== ""
        && (session.role === "ADMIN" || session.role === "USER");
}

export function readSession() {
    const storedSession = localStorage.getItem(SESSION_STORAGE_KEY);
    if (storedSession === null) {
        return null;
    }

    let session;
    try {
        session = JSON.parse(storedSession);
    } catch {
        clearSession();
        return null;
    }

    if (!isValidSession(session)) {
        clearSession();
        return null;
    }
    return session;
}

export function saveSession(session) {
    if (!isValidSession(session)) {
        throw new Error("Invalid login response");
    }

    const { token, name, email, role } = session;
    const storedSession = { token, name, email, role };
    localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(storedSession));
    return storedSession;
}

export function clearSession() {
    localStorage.removeItem(SESSION_STORAGE_KEY);
}
