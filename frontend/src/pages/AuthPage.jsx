import { useState } from "react";
import { Link as RouterLink, Navigate, useLocation, useNavigate } from "react-router-dom";
import { Alert, Box, Button, Link, Stack, TextField, Typography } from "@mui/material";
import AutoAwesomeIcon from "@mui/icons-material/AutoAwesome";
import InsightsIcon from "@mui/icons-material/Insights";
import WorkOutlinedIcon from "@mui/icons-material/WorkOutlined";

import { useAuth } from "../auth/AuthContext";
import { errorMessage } from "../api/interviewApi";
import { Logo } from "../components/Navbar";

const HIGHLIGHTS = [
    { icon: <AutoAwesomeIcon />, title: "Questions from your resume", text: "Every question is built from your own projects and skills." },
    { icon: <WorkOutlinedIcon />, title: "Tailored to the job", text: "Paste a job description and practise for that exact role." },
    { icon: <InsightsIcon />, title: "Feedback you can act on", text: "Rubric scores, model answers and a final report." },
];

/** One form for both /login and /register. */
export default function AuthPage({ mode }) {
    const isRegister = mode === "register";
    const { user, login, register } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();

    const [form, setForm] = useState({ name: "", email: "", password: "" });
    const [error, setError] = useState("");
    const [submitting, setSubmitting] = useState(false);

    if (user) {
        return <Navigate to={location.state?.from || "/"} replace />;
    }

    const update = (field) => (event) => setForm({ ...form, [field]: event.target.value });

    const submit = async (event) => {
        event.preventDefault();
        setError("");
        setSubmitting(true);

        try {
            if (isRegister) {
                await register(form);
            } else {
                await login({ email: form.email, password: form.password });
            }

            navigate(location.state?.from || "/", { replace: true });
        } catch (err) {
            setError(errorMessage(err, "Could not sign you in."));
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <Box sx={{ minHeight: "100vh", display: "grid", gridTemplateColumns: { xs: "1fr", md: "1.05fr 1fr" } }}>
            <Box
                sx={{
                    display: { xs: "none", md: "flex" },
                    flexDirection: "column",
                    justifyContent: "space-between",
                    p: 6,
                    color: "white",
                    background:
                        "radial-gradient(700px 400px at 0% 0%, rgba(6,182,212,0.35), transparent), linear-gradient(145deg,#312e81,#4f46e5 55%,#7c3aed)",
                }}
            >
                <Box sx={{ "& *": { color: "white" } }}>
                    <Logo />
                </Box>

                <Stack spacing={4}>
                    <Typography variant="h3" sx={{ maxWidth: 480 }}>
                        Walk into your next interview already warmed up.
                    </Typography>

                    <Stack spacing={3}>
                        {HIGHLIGHTS.map((item) => (
                            <Stack key={item.title} direction="row" spacing={2} sx={{ alignItems: "flex-start" }}>
                                <Box sx={{ p: 1.2, borderRadius: 2, bgcolor: "rgba(255,255,255,0.16)", display: "grid" }}>
                                    {item.icon}
                                </Box>
                                <Box>
                                    <Typography sx={{ fontWeight: 700 }}>{item.title}</Typography>
                                    <Typography sx={{ opacity: 0.85 }}>{item.text}</Typography>
                                </Box>
                            </Stack>
                        ))}
                    </Stack>
                </Stack>

                <Typography variant="body2" sx={{ opacity: 0.7 }}>
                    Powered by Gemini. Your resume is only visible to you.
                </Typography>
            </Box>

            <Box sx={{ display: "grid", placeItems: "center", p: 3 }}>
                <Box sx={{ width: "100%", maxWidth: 400 }}>
                    <Box sx={{ display: { xs: "block", md: "none" }, mb: 4 }}>
                        <Logo />
                    </Box>

                    <Typography variant="h4" gutterBottom>
                        {isRegister ? "Create your account" : "Welcome back"}
                    </Typography>
                    <Typography sx={{ color: "text.secondary", mb: 3 }}>
                        {isRegister ? "Start practising in under a minute." : "Sign in to continue your practice."}
                    </Typography>

                    <form onSubmit={submit}>
                        <Stack spacing={2}>
                            {error && <Alert severity="error">{error}</Alert>}

                            {isRegister && (
                                <TextField label="Full name" value={form.name} onChange={update("name")} required autoComplete="name" />
                            )}

                            <TextField label="Email" type="email" value={form.email} onChange={update("email")} required autoComplete="email" />

                            <TextField
                                label="Password"
                                type="password"
                                value={form.password}
                                onChange={update("password")}
                                required
                                autoComplete={isRegister ? "new-password" : "current-password"}
                                helperText={isRegister ? "At least 8 characters" : undefined}
                            />

                            <Button type="submit" variant="contained" size="large" disabled={submitting}>
                                {submitting ? "Please wait..." : isRegister ? "Create account" : "Sign in"}
                            </Button>
                        </Stack>
                    </form>

                    <Typography sx={{ color: "text.secondary", mt: 3 }}>
                        {isRegister ? "Already have an account? " : "New here? "}
                        <Link component={RouterLink} to={isRegister ? "/login" : "/register"} fontWeight={600}>
                            {isRegister ? "Sign in" : "Create an account"}
                        </Link>
                    </Typography>
                </Box>
            </Box>
        </Box>
    );
}
