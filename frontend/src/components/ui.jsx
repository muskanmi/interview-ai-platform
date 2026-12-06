import { scoreHex } from "../utils/score";
import { Alert, Box, Button, CircularProgress, Container, Paper, Stack, Typography } from "@mui/material";

/** Dark gradient page background with a centred container. */
export function PageShell({ children, maxWidth = "lg" }) {
    return (
        <Box sx={{ minHeight: "calc(100vh - 64px)", background: "linear-gradient(135deg,#0f172a,#312e81)", py: 4 }}>
            <Container maxWidth={maxWidth}>{children}</Container>
        </Box>
    );
}

export function Card({ title, children, sx }) {
    return (
        <Paper sx={{ p: 3, borderRadius: 4, ...sx }}>
            {title && (
                <Typography variant="h6" fontWeight={700} gutterBottom>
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
                <CircularProgress sx={{ color: "white" }} />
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
                <circle cx={size / 2} cy={size / 2} r={radius} fill="none" stroke="#e5e7eb" strokeWidth="12" />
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
                <Typography variant="h4" fontWeight={800}>
                    {value ?? "-"}
                </Typography>
                {label && (
                    <Typography variant="caption" color="text.secondary">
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
        return <Typography color="text.secondary">No topic data yet.</Typography>;
    }

    return (
        <Stack spacing={1.5}>
            {skills.map((skill) => (
                <Box key={skill.skill}>
                    <Stack direction="row" justifyContent="space-between">
                        <Typography variant="body2">
                            {skill.skill} <span style={{ opacity: 0.6 }}>({skill.questionCount})</span>
                        </Typography>
                        <Typography variant="body2" fontWeight={700}>
                            {skill.averageScore}/10
                        </Typography>
                    </Stack>
                    <Box sx={{ height: 10, borderRadius: 5, bgcolor: "#e5e7eb", overflow: "hidden" }}>
                        <Box sx={{ height: "100%", width: `${skill.averageScore * 10}%`, bgcolor: scoreHex(skill.averageScore) }} />
                    </Box>
                </Box>
            ))}
        </Stack>
    );
}

export function BulletList({ items, empty = "Nothing to show." }) {
    if (!items?.length) {
        return <Typography color="text.secondary">{empty}</Typography>;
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
