import { Link as RouterLink } from "react-router-dom";
import { Alert, Button, Stack, Typography } from "@mui/material";

import BadgeGrid from "../components/BadgeGrid";
import StatCard from "../components/StatCard";
import TrendChart from "../components/TrendChart";
import { Card, Loadable, PageHeader, PageShell, SkillBars } from "../components/ui";
import useFetch from "../hooks/useFetch";

/** Long-term progress: trend, strongest and weakest topics, achievements. */
export default function Progress() {
    const { data, loading, error, reload } = useFetch("/api/stats");

    const trend = (data?.trend || []).map((point) => ({ id: point.sessionId, score: point.score, label: point.label }));
    const earned = (data?.badges || []).filter((badge) => badge.earned).length;

    return (
        <PageShell>
            <PageHeader title="Your progress" subtitle="See how you are improving and what to practise next." />

            <Loadable loading={loading} error={error} onRetry={reload}>
                {data && (
                    <Stack spacing={3}>
                        <Stack direction={{ xs: "column", sm: "row" }} spacing={2}>
                            <StatCard label="Completed interviews" value={data.completedInterviews} />
                            <StatCard label="Answers given" value={data.totalAnswers} />
                            <StatCard label="Average score" value={data.averageScore != null ? `${data.averageScore}/10` : "-"} />
                            <StatCard label="Current streak" value={`${data.streakDays} d`} />
                        </Stack>

                        <Card title="Score trend">
                            {trend.length >= 2 ? (
                                <TrendChart points={trend} />
                            ) : (
                                <Stack spacing={1.5} sx={{ alignItems: "flex-start" }}>
                                    <Typography sx={{ color: "text.secondary" }}>
                                        Complete at least two interviews to see your trend.
                                    </Typography>
                                    <Button variant="contained" component={RouterLink} to="/">
                                        Practise now
                                    </Button>
                                </Stack>
                            )}
                        </Card>

                        <Stack direction={{ xs: "column", md: "row" }} spacing={3}>
                            <Card title="Focus on these topics" sx={{ flex: 1 }}>
                                {data.weakestTopics.length ? (
                                    <>
                                        <Alert severity="info" sx={{ mb: 2 }}>
                                            Your lowest scoring topics - a little practice here pays off the most.
                                        </Alert>
                                        <SkillBars skills={data.weakestTopics} />
                                    </>
                                ) : (
                                    <Typography sx={{ color: "text.secondary" }}>Answer some questions to see your weak spots.</Typography>
                                )}
                            </Card>
                            <Card title="Your strengths" sx={{ flex: 1 }}>
                                <SkillBars skills={data.strongestTopics} />
                            </Card>
                        </Stack>

                        <Card title={`Achievements (${earned}/${data.badges.length})`}>
                            <BadgeGrid badges={data.badges} />
                        </Card>
                    </Stack>
                )}
            </Loadable>
        </PageShell>
    );
}
