import { Box, Chip, LinearProgress, Paper, Stack, Typography } from "@mui/material";

const scoreColor = (score) => {
    if (score >= 8) return "success";
    if (score >= 6) return "primary";
    if (score >= 4) return "warning";
    return "error";
};

function Criterion({ label, value }) {
    return (
        <Box sx={{ flex: 1, minWidth: 140 }}>
            <Stack direction="row" sx={{ justifyContent: "space-between" }}>
                <Typography variant="body2" sx={{ color: "text.secondary" }}>
                    {label}
                </Typography>
                <Typography variant="body2" sx={{ fontWeight: 700 }}>
                    {value}/10
                </Typography>
            </Stack>
            <LinearProgress
                variant="determinate"
                value={(value ?? 0) * 10}
                color={scoreColor(value)}
                sx={{ height: 8, borderRadius: 4, mt: 0.5 }}
            />
        </Box>
    );
}

/** Shows the rubric scores, written feedback, improvements and model answer for one answer. */
export default function EvaluationCard({ evaluation }) {
    const improvements = evaluation.improvements ?? [];

    return (
        <Paper variant="outlined" sx={{ p: 3, borderRadius: 3 }}>
            <Stack direction="row" spacing={2} sx={{ alignItems: "center", mb: 2 }}>
                <Typography variant="h6" sx={{ fontWeight: 700 }}>
                    Evaluation
                </Typography>
                <Chip label={`${evaluation.score}/10`} color={scoreColor(evaluation.score)} />
            </Stack>

            <Stack direction={{ xs: "column", sm: "row" }} spacing={2} sx={{ mb: 2 }}>
                <Criterion label="Accuracy" value={evaluation.accuracyScore} />
                <Criterion label="Depth" value={evaluation.depthScore} />
                <Criterion label="Clarity" value={evaluation.clarityScore} />
            </Stack>

            <Typography sx={{ mb: 2 }}>{evaluation.feedback}</Typography>

            {improvements.length > 0 && (
                <Box sx={{ mb: 2 }}>
                    <Typography sx={{ fontWeight: 700 }}>How to improve</Typography>
                    <ul style={{ margin: "4px 0 0", paddingLeft: 20 }}>
                        {improvements.map((item) => (
                            <li key={item}>{item}</li>
                        ))}
                    </ul>
                </Box>
            )}

            {evaluation.idealAnswer && (
                <Box sx={{ p: 2, borderRadius: 2, bgcolor: "action.hover" }}>
                    <Typography gutterBottom sx={{ fontWeight: 700 }}>
                        A strong answer would look like
                    </Typography>
                    <Typography variant="body2">{evaluation.idealAnswer}</Typography>
                </Box>
            )}
        </Paper>
    );
}
