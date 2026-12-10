import { Link as RouterLink, useParams } from "react-router-dom";
import { Box, Button, Chip, Stack, Typography } from "@mui/material";

import { scoreHex } from "../utils/score";
import useFetch from "../hooks/useFetch";
import { BulletList, Card, Loadable, PageHeader, PageShell } from "../components/ui";

/** Every question with the candidate's answer, scores, feedback and the model answer. */
export default function InterviewHistory() {
    const { sessionId } = useParams();
    const { data, loading, error, reload } = useFetch(`/api/interviews/${sessionId}/history`);

    return (
        <PageShell maxWidth="md">
            <Loadable loading={loading} error={error} onRetry={reload}>
                <Stack spacing={3}>
                    <PageHeader
                        title="Your answers"
                        subtitle="Every question with your answer, scores and the model answer."
                        actions={
                            <Button variant="outlined" component={RouterLink} to={`/dashboard/${sessionId}`}>
                                Back to results
                            </Button>
                        }
                    />

                    {(data ?? []).length === 0 && <Card>No answers have been submitted yet.</Card>}

                    {(data ?? []).map((item) => (
                        <Card key={item.questionNumber}>
                            <Stack direction="row" spacing={2} sx={{ justifyContent: "space-between" }}>
                                <Typography sx={{ fontWeight: 700 }}>
                                    {item.questionNumber}. {item.question}
                                </Typography>
                                <Chip label={`${item.score}/10`} sx={{ bgcolor: scoreHex(item.score), color: "white", fontWeight: 700 }} />
                            </Stack>

                            {item.topic && <Chip size="small" label={item.topic} sx={{ my: 1 }} />}

                            <Typography variant="overline">Your answer</Typography>
                            <Typography sx={{ whiteSpace: "pre-wrap", mb: 2 }}>{item.answer}</Typography>

                            <Stack direction="row" spacing={2} sx={{ mb: 2 }}>
                                <Chip variant="outlined" label={`Accuracy ${item.accuracyScore}`} />
                                <Chip variant="outlined" label={`Depth ${item.depthScore}`} />
                                <Chip variant="outlined" label={`Clarity ${item.clarityScore}`} />
                                {item.durationSeconds > 0 && <Chip variant="outlined" label={`${item.durationSeconds}s`} />}
                            </Stack>

                            <Typography sx={{ mb: 1 }}>{item.feedback}</Typography>
                            <BulletList items={item.improvements} empty="" />

                            {item.idealAnswer && (
                                <Box sx={{ mt: 2, p: 2, borderRadius: 2, bgcolor: "action.hover" }}>
                                    <Typography gutterBottom sx={{ fontWeight: 700 }}>
                                        Model answer
                                    </Typography>
                                    <Typography variant="body2">{item.idealAnswer}</Typography>
                                </Box>
                            )}

                            {item.followupQuestion && (
                                <Box sx={{ mt: 2, pl: 2, borderLeft: "3px solid #6366f1" }}>
                                    <Typography variant="overline">Follow-up</Typography>
                                    <Typography sx={{ fontWeight: 600 }}>{item.followupQuestion}</Typography>
                                    {item.followupAnswer && <Typography sx={{ whiteSpace: "pre-wrap" }}>{item.followupAnswer}</Typography>}
                                    {item.followupScore != null && (
                                        <Typography variant="body2" sx={{ color: "text.secondary" }}>
                                            Score {item.followupScore}/10 - {item.followupFeedback}
                                        </Typography>
                                    )}
                                </Box>
                            )}
                        </Card>
                    ))}
                </Stack>
            </Loadable>
        </PageShell>
    );
}
