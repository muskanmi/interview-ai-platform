import { useState } from "react";
import { Link as RouterLink, Navigate, useLocation, useNavigate } from "react-router-dom";
import { Alert, Box, Button, Card, CardContent, Link, Stack, TextField, Typography } from "@mui/material";

import { useAuth } from "../auth/AuthContext";
import { errorMessage } from "../api/interviewApi";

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
        <Box
            sx={{
                minHeight: "100vh",
                display: "grid",
                placeItems: "center",
                p: 3,
                background: "linear-gradient(135deg,#0f172a,#312e81)",
            }}
        >
            <Card sx={{ width: "100%", maxWidth: 440, borderRadius: 4 }} elevation={12}>
                <CardContent sx={{ p: 4 }}>
                    <Typography variant="h4" fontWeight={800} gutterBottom>
                        {isRegister ? "Create your account" : "Welcome back"}
                    </Typography>

                    <Typography color="text.secondary" sx={{ mb: 3 }}>
                        AI Mock Interview - practise with questions built from your own resume.
                    </Typography>

                    <form onSubmit={submit}>
                        <Stack spacing={2}>
                            {error && <Alert severity="error">{error}</Alert>}

                            {isRegister && (
                                <TextField
                                    label="Full name"
                                    value={form.name}
                                    onChange={update("name")}
                                    required
                                    autoComplete="name"
                                />
                            )}

                            <TextField
                                label="Email"
                                type="email"
                                value={form.email}
                                onChange={update("email")}
                                required
                                autoComplete="email"
                            />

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
                                {submitting ? "Please wait..." : isRegister ? "Sign up" : "Sign in"}
                            </Button>
                        </Stack>
                    </form>

                    <Typography sx={{ mt: 3 }} textAlign="center">
                        {isRegister ? "Already have an account? " : "New here? "}
                        <Link component={RouterLink} to={isRegister ? "/login" : "/register"}>
                            {isRegister ? "Sign in" : "Create an account"}
                        </Link>
                    </Typography>
                </CardContent>
            </Card>
        </Box>
    );
}
