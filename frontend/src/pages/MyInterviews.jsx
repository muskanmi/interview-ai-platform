import { useState } from "react";
import { Link as RouterLink, useNavigate } from "react-router-dom";
import { Alert, Button, Chip, Stack, Typography } from "@mui/material";

import interviewApi, { errorMessage, retakeInterviewApi } from "../api/interviewApi";
import TrendChart from "../components/TrendChart";
import { Card, Loadable, PageHeader, PageShell } from "../components/ui";
import useFetch from "../hooks/useFetch";
import { scoreHex } from "../utils/score";

const formatDate = (value) =>
    value ? new Date(value).toLocaleDateString(undefined, { day: "numeric", month: "short", year: "numeric" }) : "";

/** The signed-in user's past interviews with a score trend. */
export default function MyInterviews() {
    const navigate = useNavigate();
    const { data, loading, error, reload } = useFetch("/api/interviews");
    const [actionError, setActionError] = useState("");

    const interviews = data ?? [];

    // Oldest first so the chart reads left to right.
    const trend = interviews
        .filter((item) => item.completed && item.averageScore != null)
        .slice()
        .reverse()
        .map((item, index) => ({ id: item.id, score: item.averageScore, label: `#${index + 1}` }));

    const open = (item) => navigate(item.completed ? `/dashboard/${item.id}` : `/interview/${item.id}`);

    const retake = async (item) => {
        try {
            const response = await retakeInterviewApi(item.id);

            navigate(`/setup/${response.data.id}`);
        } catch (err) {
            setActionError(errorMessage(err, "Could not start the interview."));
        }
    };

    const remove = async (item) => {
        if (!window.confirm("Delete this interview and all its answers?")) {
            return;
        }

        try {
            await interviewApi.delete(`/api/interviews/${item.id}`);
            setActionError("");
            reload();
        } catch (err) {
            setActionError(errorMessage(err, "Could not delete the interview."));
        }
    };

    return (
        <PageShell maxWidth="md">
            <Loadable loading={loading} error={error} onRetry={reload}>
                <Stack spacing={3}>
                    <PageHeader
                        title="My interviews"
                        subtitle="Everything you have practised, with your score trend."
                        actions={
                            <Button variant="contained" component={RouterLink} to="/upload">
                                New interview
                            </Button>
                        }
                    />

                    {actionError && <Alert severity="error">{actionError}</Alert>}

                    {trend.length >= 2 && (
                        <Card title="Score trend">
                            <TrendChart points={trend} />
                        </Card>
                    )}

                    {interviews.length === 0 && (
                        <Card>
                            <Typography gutterBottom>You have not taken an interview yet.</Typography>
                            <Button variant="contained" component={RouterLink} to="/upload">
                                Upload a resume and start
                            </Button>
                        </Card>
                    )}

                    {interviews.map((item) => (
                        <Card key={item.id}>
                            <Stack direction={{ xs: "column", sm: "row" }} spacing={2} sx={{ justifyContent: "space-between" }}>
                                <div>
                                    <Typography sx={{ fontWeight: 700 }}>{item.targetRole || item.resumeName || `Interview #${item.id}`}</Typography>
                                    <Typography variant="body2" sx={{ color: "text.secondary" }}>
                                        {formatDate(item.startedAt)} - {item.answeredQuestions}/{item.totalQuestions} answered
                                    </Typography>
                                    <Stack direction="row" spacing={1} sx={{ mt: 1 }}>
                                        {item.interviewType && <Chip size="small" label={item.interviewType} />}
                                        {item.difficulty && <Chip size="small" variant="outlined" label={item.difficulty} />}
                                        <Chip size="small" color={item.completed ? "success" : "warning"} label={item.completed ? "Completed" : "In progress"} />
                                    </Stack>
                                </div>

                                <Stack direction="row" spacing={1} sx={{ alignItems: "center" }}>
                                    {item.averageScore != null && (
                                        <Chip label={`${item.averageScore}/10`} sx={{ bgcolor: scoreHex(item.averageScore), color: "white", fontWeight: 700 }} />
                                    )}
                                    <Button variant="contained" onClick={() => open(item)}>
                                        {item.completed ? "Results" : "Resume"}
                                    </Button>
                                    {item.completed && (
                                        <Button onClick={() => retake(item)}>Retake</Button>
                                    )}
                                    <Button color="error" onClick={() => remove(item)}>
                                        Delete
                                    </Button>
                                </Stack>
                            </Stack>
                        </Card>
                    ))}
                </Stack>
            </Loadable>
        </PageShell>
    );
}
