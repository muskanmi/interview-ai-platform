import { Box, Paper, Typography } from "@mui/material";
import EmojiEventsIcon from "@mui/icons-material/EmojiEvents";
import LockOutlinedIcon from "@mui/icons-material/LockOutlined";

/** Achievement badges; locked ones are dimmed. */
export default function BadgeGrid({ badges }) {
    return (
        <Box sx={{ display: "grid", gap: 2, gridTemplateColumns: { xs: "1fr 1fr", md: "repeat(4, 1fr)" } }}>
            {badges.map((badge) => (
                <Paper
                    key={badge.id}
                    variant="outlined"
                    sx={{
                        p: 2,
                        borderRadius: 4,
                        textAlign: "center",
                        opacity: badge.earned ? 1 : 0.5,
                        borderColor: badge.earned ? "primary.main" : "divider",
                    }}
                >
                    {badge.earned ? (
                        <EmojiEventsIcon sx={{ fontSize: 34, color: "warning.main" }} />
                    ) : (
                        <LockOutlinedIcon sx={{ fontSize: 34, color: "text.secondary" }} />
                    )}
                    <Typography sx={{ fontWeight: 700, mt: 0.5 }}>{badge.title}</Typography>
                    <Typography variant="caption" sx={{ color: "text.secondary" }}>
                        {badge.description}
                    </Typography>
                </Paper>
            ))}
        </Box>
    );
}
