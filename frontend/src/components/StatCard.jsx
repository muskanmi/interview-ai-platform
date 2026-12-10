import { Paper, Typography } from "@mui/material";

/** A single headline number with a small caption. */
export default function StatCard({ label, value, hint, icon }) {
    return (
        <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 4, flex: 1, minWidth: 0 }}>
            <Typography variant="body2" sx={{ color: "text.secondary", display: "flex", alignItems: "center", gap: 0.75 }}>
                {icon}
                {label}
            </Typography>
            <Typography variant="h4" sx={{ fontWeight: 800, mt: 0.5 }}>
                {value}
            </Typography>
            {hint && (
                <Typography variant="caption" sx={{ color: "text.secondary" }}>
                    {hint}
                </Typography>
            )}
        </Paper>
    );
}
