import { useCallback, useMemo, useState } from "react";
import { CssBaseline, ThemeProvider } from "@mui/material";

import { ColorModeContext } from "./colorModeContext";
import { createAppTheme } from "./theme";

const KEY = "interviewai.theme";

const initialMode = () => {
    try {
        const saved = localStorage.getItem(KEY);

        if (saved === "light" || saved === "dark") {
            return saved;
        }
    } catch {
        // storage unavailable: fall back to the system preference
    }

    return window.matchMedia?.("(prefers-color-scheme: dark)").matches ? "dark" : "light";
};

/** Provides the MUI theme and a light/dark toggle that remembers the choice. */
export default function ColorModeProvider({ children }) {
    const [mode, setMode] = useState(initialMode);

    const toggle = useCallback(() => {
        setMode((current) => {
            const next = current === "dark" ? "light" : "dark";

            try {
                localStorage.setItem(KEY, next);
            } catch {
                // ignore
            }

            return next;
        });
    }, []);

    const theme = useMemo(() => createAppTheme(mode), [mode]);
    const value = useMemo(() => ({ mode, toggle }), [mode, toggle]);

    return (
        <ColorModeContext.Provider value={value}>
            <ThemeProvider theme={theme}>
                <CssBaseline />
                {children}
            </ThemeProvider>
        </ColorModeContext.Provider>
    );
}
