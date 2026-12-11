import { useEffect, useState } from "react";
import { Box, CircularProgress, Typography } from "@mui/material";
import { Navigate, useLocation } from "react-router-dom";

import { useAuth } from "./AuthContext";

/** Shown while the session is checked; explains the wait if the free server is still starting. */
function WakingUp() {
    const [slow, setSlow] = useState(false);

    useEffect(() => {
        const timer = setTimeout(() => setSlow(true), 3000);
        return () => clearTimeout(timer);
    }, []);

    return (
        <Box sx={{ minHeight: "100vh", display: "grid", placeItems: "center", textAlign: "center", p: 3 }}>
            <Box>
                <CircularProgress />
                {slow && (
                    <>
                        <Typography sx={{ mt: 3, fontWeight: 700 }}>Waking up the server...</Typography>
                        <Typography variant="body2" sx={{ color: "text.secondary", maxWidth: 360, mt: 0.5 }}>
                            The free hosting sleeps when idle. This can take up to two minutes the first time, then it is fast.
                        </Typography>
                    </>
                )}
            </Box>
        </Box>
    );
}

/** Renders its children only for a signed-in user, otherwise redirects to /login. */
export default function ProtectedRoute({ children }) {
    const { user, loading } = useAuth();
    const location = useLocation();

    if (loading) {
        return <WakingUp />;
    }

    if (!user) {
        return <Navigate to="/login" replace state={{ from: location.pathname }} />;
    }

    return children;
}
