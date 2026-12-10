import { Box, Chip, Stack, ThemeProvider, Typography } from "@mui/material";

import { createAppTheme } from "../theme";
import { BulletList, Card, ScoreRing, SkillBars } from "./ui";

const lightTheme = createAppTheme("light");
const RECOMMENDATION_COLORS = { "strong hire": "success", hire: "success", "no hire": "error", "strong no hire": "error" };

/** The printable report card. Always light so the exported PDF looks the same for everyone. */
export default function ReportBody({ report: r, reportRef }) {
    const recommendationColor = RECOMMENDATION_COLORS[(r.hiringRecommendation || "").toLowerCase()] || "default";

    return (
        <ThemeProvider theme={lightTheme}>
            <Box ref={reportRef} sx={{ bgcolor: "#ffffff", color: "#0f172a", borderRadius: 4, p: { xs: 2.5, sm: 4 } }}>
                <Stack direction={{ xs: "column", sm: "row" }} spacing={4} sx={{ alignItems: "center", mb: 3 }}>
                    <ScoreRing value={r.averageScore} label={r.performanceLevel} />
                    <Stack spacing={1}>
                        <Typography variant="h4" sx={{ fontWeight: 800 }}>
                            Interview report
                        </Typography>
                        <Typography sx={{ color: "text.secondary" }}>{r.targetRole || "General interview"}</Typography>
                        <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: "wrap" }}>
                            {r.hiringRecommendation && <Chip color={recommendationColor} label={r.hiringRecommendation} />}
                            {r.technicalLevel && <Chip variant="outlined" label={`Technical: ${r.technicalLevel}`} />}
                            {r.communicationLevel && <Chip variant="outlined" label={`Communication: ${r.communicationLevel}`} />}
                        </Stack>
                    </Stack>
                </Stack>

                <Typography sx={{ mb: 3 }}>{r.overallSummary}</Typography>

                <Stack spacing={3}>
                    <Section title="Score by topic">
                        <SkillBars skills={r.skillBreakdown} />
                    </Section>
                    <Section title="Strengths">
                        <BulletList items={r.strengths} />
                    </Section>
                    <Section title="Areas to improve">
                        <BulletList items={r.weaknesses} />
                    </Section>
                    <Section title="Recommendations">
                        <BulletList items={r.recommendations} />
                    </Section>
                </Stack>
            </Box>
        </ThemeProvider>
    );
}

function Section({ title, children }) {
    return (
        <Card title={title} sx={{ boxShadow: "none", border: "1px solid #e5e7eb" }}>
            {children}
        </Card>
    );
}
