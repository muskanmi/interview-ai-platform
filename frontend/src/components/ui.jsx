import { scoreHex } from "../utils/score";
import { Alert, Box, Button, CircularProgress, Container, Paper, Stack, Typography } from "@mui/material";

/** Page background with a soft glow and a centred container. */
export function PageShell({ children, maxWidth = "lg" }) {
    return (
        <Box
            sx={{
                minHeight: "calc(100vh - 65px)",
                py: { xs: 3, md: 5 },
                background: (theme) =>
                    theme.palette.mode === "dark"
                        ? "radial-gradient(900px 420px at 50% -120px, rgba(129,140,248,0.20), transparent)"
                        : "radial-gradient(900px 420px at 50% -120px, rgba(79,70,229,0.10), transparent)",
            }}
        >
            <Container maxWidth={maxWidth}>{children}</Container>
        </Box>
    );
}

export function PageHeader({ title, subtitle, actions }) {
    return (
        <Stack direction={{ xs: "column", sm: "row" }} spacing={2} sx={{ justifyContent: "space-between", alignItems: { xs: "flex-start", sm: "center" }, mb: 3 }}>
            <Box>
                <Typography variant="h4" component="h1">
                    {title}
                </Typography>
                {subtitle && (
                    <Typography sx={{ color: "text.secondary", mt: 0.5 }}>
                        {subtitle}
                    </Typography>
                )}
            </Box>
            {actions && <Stack direction="row" spacing={1}>{actions}</Stack>}
        </Stack>
    );
}

export function Card({ title, children, sx }) {
    return (
        <Paper variant="outlined" sx={{ p: { xs: 2.5, md: 3 }, borderRadius: 4, ...sx }}>
            {title && (
                <Typography variant="h6" gutterBottom>
                    {title}
                </Typography>
            )}
            {children}
        </Paper>
    );
}

/** Spinner, error with retry, or the children once data is ready. */
export function Loadable({ loading, error, onRetry, children }) {
    if (loading) {
        return (
            <Box sx={{ minHeight: "50vh", display: "grid", placeItems: "center" }}>
                <CircularProgress />
            </Box>
        );
    }

    if (error) {
        return (
            <Alert severity="error" action={onRetry && <Button onClick={onRetry}>Retry</Button>}>
                {error}
            </Alert>
        );
    }

    return children;
}

/** Circular score gauge, value out of `max`. */
export function ScoreRing({ value, max = 10, size = 160, label }) {
    const radius = size / 2 - 12;
    const circumference = 2 * Math.PI * radius;
    const fraction = Math.max(0, Math.min(1, (value ?? 0) / max));
    const color = scoreHex(max === 10 ? value : (value / max) * 10);

    return (
        <Box sx={{ position: "relative", width: size, height: size }}>
            <svg width={size} height={size} role="img" aria-label={`Score ${value} out of ${max}`}>
                <circle cx={size / 2} cy={size / 2} r={radius} fill="none" stroke="currentColor" strokeOpacity="0.15" strokeWidth="12" />
                <circle
                    cx={size / 2}
                    cy={size / 2}
                    r={radius}
                    fill="none"
                    stroke={color}
                    strokeWidth="12"
                    strokeLinecap="round"
                    strokeDasharray={`${circumference * fraction} ${circumference}`}
                    transform={`rotate(-90 ${size / 2} ${size / 2})`}
                />
            </svg>
            <Stack sx={{ position: "absolute", inset: 0, alignItems: "center", justifyContent: "center" }}>
                <Typography variant="h4" sx={{ fontWeight: 800 }}>
                    {value ?? "-"}
                </Typography>
                {label && (
                    <Typography variant="caption" sx={{ color: "text.secondary" }}>
                        {label}
                    </Typography>
                )}
            </Stack>
        </Box>
    );
}

/** Horizontal bars, one per skill/topic, scored out of 10. */
export function SkillBars({ skills }) {
    if (!skills?.length) {
        return <Typography sx={{ color: "text.secondary" }}>No topic data yet.</Typography>;
    }

    return (
        <Stack spacing={1.5}>
            {skills.map((skill) => (
                <Box key={skill.skill}>
                    <Stack direction="row" sx={{ justifyContent: "space-between" }}>
                        <Typography variant="body2">
                            {skill.skill} <span style={{ opacity: 0.6 }}>({skill.questionCount})</span>
                        </Typography>
                        <Typography variant="body2" sx={{ fontWeight: 700 }}>
                            {skill.averageScore}/10
                        </Typography>
                    </Stack>
                    <Box sx={{ height: 10, borderRadius: 5, bgcolor: "action.hover", overflow: "hidden" }}>
                        <Box sx={{ height: "100%", width: `${skill.averageScore * 10}%`, bgcolor: scoreHex(skill.averageScore) }} />
                    </Box>
                </Box>
            ))}
        </Stack>
    );
}

export function BulletList({ items, empty = "Nothing to show." }) {
    if (!items?.length) {
        return <Typography sx={{ color: "text.secondary" }}>{empty}</Typography>;
    }

    return (
        <ul style={{ margin: 0, paddingLeft: 20 }}>
            {items.map((item) => (
                <li key={item} style={{ marginBottom: 6 }}>
                    {item}
                </li>
            ))}
        </ul>
    );
}
