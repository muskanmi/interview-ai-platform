import { Box, CircularProgress } from "@mui/material";
import { Navigate, useLocation } from "react-router-dom";

import { useAuth } from "./AuthContext";

/** Renders its children only for a signed-in user, otherwise redirects to /login. */
export default function ProtectedRoute({ children }) {
    const { user, loading } = useAuth();
    const location = useLocation();

    if (loading) {
        return (
            <Box sx={{ minHeight: "100vh", display: "grid", placeItems: "center" }}>
                <CircularProgress />
            </Box>
        );
    }

    if (!user) {
        return <Navigate to="/login" replace state={{ from: location.pathname }} />;
    }

    return children;
}
