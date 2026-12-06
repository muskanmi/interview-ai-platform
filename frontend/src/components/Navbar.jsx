import { Link as RouterLink, useNavigate } from "react-router-dom";
import { AppBar, Button, Stack, Toolbar, Typography } from "@mui/material";

import { useAuth } from "../auth/AuthContext";

export default function Navbar() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const signOut = () => {
        logout();
        navigate("/login", { replace: true });
    };

    return (
        <AppBar position="static" elevation={0} sx={{ bgcolor: "#020617" }}>
            <Toolbar>
                <Typography
                    variant="h6"
                    component={RouterLink}
                    to="/"
                    sx={{ flexGrow: 1, color: "inherit", textDecoration: "none", fontWeight: 800 }}
                >
                    AI Mock Interview
                </Typography>

                <Stack direction="row" spacing={1} alignItems="center">
                    <Button color="inherit" component={RouterLink} to="/">
                        New interview
                    </Button>
                    <Button color="inherit" component={RouterLink} to="/interviews">
                        My interviews
                    </Button>
                    {user && (
                        <Typography variant="body2" sx={{ display: { xs: "none", md: "block" }, opacity: 0.8 }}>
                            {user.name}
                        </Typography>
                    )}
                    <Button color="inherit" variant="outlined" size="small" onClick={signOut}>
                        Sign out
                    </Button>
                </Stack>
            </Toolbar>
        </AppBar>
    );
}
