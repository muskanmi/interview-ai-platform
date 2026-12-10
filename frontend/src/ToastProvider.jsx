import { useCallback, useMemo, useState } from "react";
import { Alert, Snackbar } from "@mui/material";

import { ToastContext } from "./toastContext";

/** Small notification at the bottom of the screen. */
export default function ToastProvider({ children }) {
    const [toast, setToast] = useState(null);

    const show = useCallback((message, severity = "info") => {
        setToast({ message, severity, key: Date.now() });
    }, []);

    const value = useMemo(() => ({ show }), [show]);

    return (
        <ToastContext.Provider value={value}>
            {children}
            <Snackbar
                key={toast?.key}
                open={Boolean(toast)}
                autoHideDuration={4000}
                onClose={() => setToast(null)}
                anchorOrigin={{ vertical: "bottom", horizontal: "center" }}
            >
                {toast ? (
                    <Alert severity={toast.severity} variant="filled" onClose={() => setToast(null)}>
                        {toast.message}
                    </Alert>
                ) : undefined}
            </Snackbar>
        </ToastContext.Provider>
    );
}
