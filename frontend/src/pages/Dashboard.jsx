import { Link as RouterLink, useParams } from "react-router-dom";
import { Button, Chip, Stack, Typography } from "@mui/material";

import { scoreHex } from "../utils/score";
import useFetch from "../hooks/useFetch";
import { BulletList, Card, Loadable, PageShell, ScoreRing, SkillBars } from "../components/ui";

const label = (value) => (value ? value.charAt(0) + value.slice(1).toLowerCase().replace("_", " ") : "");

/** Result overview shown right after an interview is finished. */
export default function Dashboard() {
    const { sessionId } = useParams();
    const dashboard = useFetch(`/api/interviews/${sessionId}/dashboard`);
    const history = useFetch(`/api/interviews/${sessionId}/history`);

    const d = dashboard.data;

    return (
        <PageShell maxWidth="md">
            <Loadable loading={dashboard.loading || history.loading} error={dashboard.error || history.error} onRetry={dashboard.reload}>
                {d && (
                    <Stack spacing={3}>
                        <Card>
                            <Stack direction={{ xs: "column", sm: "row" }} spacing={4} sx={{ alignItems: "center" }}>
                                <ScoreRing value={d.averageScore} label="average" />

                                <Stack spacing={1}>
                                    <Typography variant="h4" sx={{ fontWeight: 800 }}>
                                        {d.performanceLevel || "In progress"}
                                    </Typography>
                                    <Typography sx={{ color: "text.secondary" }}>
                                        {d.answeredQuestions} of {d.totalQuestions} questions answered
                                    </Typography>
                                    <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: "wrap" }}>
                                        {d.targetRole && <Chip label={d.targetRole} />}
                                        {d.interviewType && <Chip variant="outlined" label={label(d.interviewType)} />}
                                        {d.difficulty && <Chip variant="outlined" label={label(d.difficulty)} />}
                                    </Stack>
                                </Stack>
                            </Stack>
                        </Card>

                        <Card title="Score by topic">
                            <SkillBars skills={d.skillBreakdown} />
                        </Card>

                        <Card title="Question by question">
                            <Stack spacing={2}>
                                {(history.data ?? []).map((item) => (
                                    <Stack key={item.questionNumber} direction="row" spacing={2} sx={{ alignItems: "flex-start" }}>
                                        <Chip
                                            label={`${item.score}/10`}
                                            sx={{ bgcolor: scoreHex(item.score), color: "white", fontWeight: 700 }}
                                        />
                                        <div>
                                            <Typography sx={{ fontWeight: 600 }}>
                                                {item.questionNumber}. {item.question}
                                            </Typography>
                                            <Typography variant="body2" sx={{ color: "text.secondary" }}>
                                                {item.feedback}
                                            </Typography>
                                            {item.improvements?.length > 0 && <BulletList items={item.improvements} />}
                                        </div>
                                    </Stack>
                                ))}
                            </Stack>
                        </Card>

                        <Stack direction={{ xs: "column", sm: "row" }} spacing={2}>
                            <Button variant="contained" component={RouterLink} to={`/report/${sessionId}`} disabled={!d.completed}>
                                Full report
                            </Button>
                            <Button variant="outlined" component={RouterLink} to={`/history/${sessionId}`}>
                                Review my answers
                            </Button>
                            <Button variant="outlined" component={RouterLink} to="/">
                                New interview
                            </Button>
                        </Stack>
                    </Stack>
                )}
            </Loadable>
        </PageShell>
    );
}
