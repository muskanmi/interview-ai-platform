import { createTheme } from "@mui/material/styles";

/** One theme for the whole app, in light or dark. */
export const createAppTheme = (mode) => {
    const dark = mode === "dark";

    return createTheme({
        palette: {
            mode,
            primary: { main: dark ? "#818cf8" : "#4f46e5" },
            secondary: { main: "#06b6d4" },
            success: { main: "#10b981" },
            warning: { main: "#f59e0b" },
            error: { main: "#ef4444" },
            background: dark
                ? { default: "#0b1020", paper: "#121933" }
                : { default: "#f5f6fb", paper: "#ffffff" },
            divider: dark ? "rgba(255,255,255,0.10)" : "rgba(15,23,42,0.10)",
        },
        typography: {
            fontFamily: '"Inter", system-ui, -apple-system, "Segoe UI", Roboto, sans-serif',
            h3: { fontWeight: 800, letterSpacing: "-0.02em" },
            h4: { fontWeight: 800, letterSpacing: "-0.02em" },
            h5: { fontWeight: 700 },
            h6: { fontWeight: 700 },
            button: { textTransform: "none", fontWeight: 600 },
        },
        components: {
            MuiButton: {
                defaultProps: { disableElevation: true },
                styleOverrides: { root: { borderRadius: 10 } },
            },
            MuiPaper: { styleOverrides: { root: { backgroundImage: "none" } } },
            MuiOutlinedInput: { styleOverrides: { root: { borderRadius: 10 } } },
            MuiChip: { styleOverrides: { root: { fontWeight: 600 } } },
            MuiCssBaseline: {
                styleOverrides: { body: { WebkitFontSmoothing: "antialiased" } },
            },
        },
    });
};
