import { useState } from "react";
import { Link as RouterLink, NavLink, useNavigate } from "react-router-dom";
import {
    AppBar,
    Avatar,
    Box,
    Button,
    Divider,
    IconButton,
    ListItemIcon,
    Menu,
    MenuItem,
    Stack,
    Toolbar,
    Tooltip,
    Typography,
} from "@mui/material";
import DarkModeIcon from "@mui/icons-material/DarkMode";
import HomeIcon from "@mui/icons-material/Home";
import InsightsIcon from "@mui/icons-material/Insights";
import PersonIcon from "@mui/icons-material/Person";
import HistoryIcon from "@mui/icons-material/History";
import LightModeIcon from "@mui/icons-material/LightMode";
import LogoutIcon from "@mui/icons-material/Logout";
import MenuIcon from "@mui/icons-material/Menu";
import PsychologyIcon from "@mui/icons-material/Psychology";

import { useAuth } from "../auth/AuthContext";
import useColorMode from "../useColorMode";

const LINKS = [
    { to: "/", label: "Home", icon: <HomeIcon fontSize="small" />, end: true },
    { to: "/progress", label: "Progress", icon: <InsightsIcon fontSize="small" /> },
    { to: "/interviews", label: "My interviews", icon: <HistoryIcon fontSize="small" /> },
];

export function Logo() {
    return (
        <Stack direction="row" spacing={1.2} sx={{ alignItems: "center" }}>
            <Box
                sx={{
                    width: 34,
                    height: 34,
                    borderRadius: 2,
                    display: "grid",
                    placeItems: "center",
                    color: "white",
                    background: "linear-gradient(135deg,#6366f1,#06b6d4)",
                }}
            >
                <PsychologyIcon fontSize="small" />
            </Box>
            <Typography sx={{ fontWeight: 800, letterSpacing: "-0.02em", fontSize: 19 }}>
                InterviewAI
            </Typography>
        </Stack>
    );
}

export default function Navbar() {
    const { user, logout } = useAuth();
    const { mode, toggle } = useColorMode();
    const navigate = useNavigate();
    const [anchor, setAnchor] = useState(null);
    const [mobileAnchor, setMobileAnchor] = useState(null);

    const signOut = () => {
        setAnchor(null);
        logout();
        navigate("/login", { replace: true });
    };

    const initials = (user?.name || "?")
        .split(" ")
        .map((part) => part[0])
        .slice(0, 2)
        .join("")
        .toUpperCase();

    return (
        <AppBar
            position="sticky"
            elevation={0}
            color="inherit"
            sx={{ bgcolor: "background.paper", borderBottom: 1, borderColor: "divider" }}
        >
            <Toolbar sx={{ gap: 2 }}>
                <Box component={RouterLink} to="/" sx={{ color: "inherit", textDecoration: "none", flexGrow: { xs: 1, md: 0 } }}>
                    <Logo />
                </Box>

                <Stack direction="row" spacing={0.5} sx={{ ml: 3, flexGrow: 1, display: { xs: "none", md: "flex" } }}>
                    {LINKS.map((link) => (
                        <Button
                            key={link.to}
                            component={NavLink}
                            to={link.to}
                            end={link.end}
                            color="inherit"
                            startIcon={link.icon}
                            sx={{ "&.active": { bgcolor: "action.selected", color: "primary.main" } }}
                        >
                            {link.label}
                        </Button>
                    ))}
                </Stack>

                <Tooltip title={mode === "dark" ? "Light mode" : "Dark mode"}>
                    <IconButton onClick={toggle} aria-label="Toggle colour mode">
                        {mode === "dark" ? <LightModeIcon /> : <DarkModeIcon />}
                    </IconButton>
                </Tooltip>

                <IconButton
                    sx={{ display: { xs: "inline-flex", md: "none" } }}
                    onClick={(event) => setMobileAnchor(event.currentTarget)}
                    aria-label="Open menu"
                >
                    <MenuIcon />
                </IconButton>

                <IconButton onClick={(event) => setAnchor(event.currentTarget)} aria-label="Account menu" sx={{ p: 0.5 }}>
                    <Avatar sx={{ width: 34, height: 34, bgcolor: "primary.main", fontSize: 14, fontWeight: 700 }}>
                        {initials}
                    </Avatar>
                </IconButton>
            </Toolbar>

            <Menu anchorEl={mobileAnchor} open={Boolean(mobileAnchor)} onClose={() => setMobileAnchor(null)}>
                {LINKS.map((link) => (
                    <MenuItem
                        key={link.to}
                        component={RouterLink}
                        to={link.to}
                        onClick={() => setMobileAnchor(null)}
                    >
                        <ListItemIcon>{link.icon}</ListItemIcon>
                        {link.label}
                    </MenuItem>
                ))}
            </Menu>

            <Menu anchorEl={anchor} open={Boolean(anchor)} onClose={() => setAnchor(null)}>
                <Box sx={{ px: 2, py: 1 }}>
                    <Typography sx={{ fontWeight: 700 }}>{user?.name}</Typography>
                    <Typography variant="body2" sx={{ color: "text.secondary" }}>
                        {user?.email}
                    </Typography>
                </Box>
                <Divider />
                <MenuItem
                    component={RouterLink}
                    to="/profile"
                    onClick={() => setAnchor(null)}
                >
                    <ListItemIcon>
                        <PersonIcon fontSize="small" />
                    </ListItemIcon>
                    Profile
                </MenuItem>
                <MenuItem onClick={signOut}>
                    <ListItemIcon>
                        <LogoutIcon fontSize="small" />
                    </ListItemIcon>
                    Sign out
                </MenuItem>
            </Menu>
        </AppBar>
    );
}
