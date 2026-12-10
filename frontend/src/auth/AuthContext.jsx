import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";

import { getToken, loginApi, meApi, registerApi, setToken } from "../api/interviewApi";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(() => Boolean(getToken()));

    // Restore the session from a stored token.
    useEffect(() => {
        if (!getToken()) {
            return;
        }

        meApi()
            .then((response) => setUser(response.data))
            .catch(() => setToken(null))
            .finally(() => setLoading(false));
    }, []);

    // The API layer fires this when the server rejects the token.
    useEffect(() => {
        const onExpired = () => setUser(null);

        window.addEventListener("auth:expired", onExpired);

        return () => window.removeEventListener("auth:expired", onExpired);
    }, []);

    const completeAuth = useCallback((response) => {
        setToken(response.data.token);
        setUser(response.data.user);
    }, []);

    const login = useCallback(
        async (credentials) => completeAuth(await loginApi(credentials)),
        [completeAuth]
    );

    const register = useCallback(
        async (details) => completeAuth(await registerApi(details)),
        [completeAuth]
    );

    const logout = useCallback(() => {
        setToken(null);
        setUser(null);
    }, []);

    const value = useMemo(
        () => ({ user, loading, login, register, logout, setUser }),
        [user, loading, login, register, logout]
    );

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
    const context = useContext(AuthContext);

    if (!context) {
        throw new Error("useAuth must be used inside AuthProvider");
    }

    return context;
}
