import { useState } from "react";
import { Link as RouterLink, useNavigate } from "react-router-dom";
import { Alert, Box, Button, Chip, IconButton, Skeleton, Stack, Tooltip, Typography } from "@mui/material";
import AddIcon from "@mui/icons-material/Add";
import DeleteOutlineIcon from "@mui/icons-material/DeleteOutlined";
import DescriptionIcon from "@mui/icons-material/Description";
import LocalFireDepartmentIcon from "@mui/icons-material/LocalFireDepartment";
import PlayArrowIcon from "@mui/icons-material/PlayArrow";

import { deleteResumeApi, errorMessage } from "../api/interviewApi";
import { useAuth } from "../auth/AuthContext";
import ConfirmDialog from "../components/ConfirmDialog";
import QuickPractice from "../components/QuickPractice";
import StatCard from "../components/StatCard";
import { Card, PageHeader, PageShell } from "../components/ui";
import useFetch from "../hooks/useFetch";
import useToast from "../useToast";

const formatDate = (value) => (value ? new Date(value).toLocaleDateString(undefined, { day: "numeric", month: "short", year: "numeric" }) : "");

/** Landing page after sign-in: numbers, what to continue, and the resume library. */
export default function Home() {
    const { user } = useAuth();
    const navigate = useNavigate();
    const toast = useToast();

    const stats = useFetch("/api/stats");
    const resumes = useFetch("/api/resumes");
    const interviews = useFetch("/api/interviews");

    const [toDelete, setToDelete] = useState(null);
    const [deleting, setDeleting] = useState(false);

    const firstName = (user?.name || "").split(" ")[0];
    const unfinished = (interviews.data || []).find((item) => !item.completed);
    const data = stats.data;

    const confirmDelete = async () => {
        setDeleting(true);

        try {
            await deleteResumeApi(toDelete.id);
            toast.success("Resume deleted");
            setToDelete(null);
            resumes.reload();
            stats.reload();
            interviews.reload();
        } catch (err) {
            toast.error(errorMessage(err));
        } finally {
            setDeleting(false);
        }
    };

    return (
        <PageShell>
            <PageHeader
                title={firstName ? `Welcome back, ${firstName}` : "Welcome back"}
                subtitle="Pick up where you left off or start a new practice interview."
                actions={
                    <Button variant="contained" startIcon={<AddIcon />} component={RouterLink} to="/upload">
                        Upload resume
                    </Button>
                }
            />

            <Stack spacing={3}>
                {stats.error && <Alert severity="error">{stats.error}</Alert>}

                <Stack direction={{ xs: "column", sm: "row" }} spacing={2} useFlexGap sx={{ flexWrap: "wrap" }}>
                    {stats.loading ? (
                        [0, 1, 2, 3].map((key) => <Skeleton key={key} variant="rounded" height={104} sx={{ flex: 1, minWidth: 140, borderRadius: 4 }} />)
                    ) : (
                        <>
                            <StatCard label="Interviews" value={data?.totalInterviews ?? 0} hint={`${data?.completedInterviews ?? 0} completed`} />
                            <StatCard label="Average score" value={data?.averageScore != null ? `${data.averageScore}/10` : "-"} hint="across all answers" />
                            <StatCard label="Best interview" value={data?.bestScore != null ? `${data.bestScore}/10` : "-"} hint="highest average" />
                            <StatCard
                                label="Streak"
                                icon={<LocalFireDepartmentIcon fontSize="small" color={data?.streakDays ? "warning" : "disabled"} />}
                                value={`${data?.streakDays ?? 0} day${data?.streakDays === 1 ? "" : "s"}`}
                                hint="days practised in a row"
                            />
                        </>
                    )}
                </Stack>

                {unfinished && (
                    <Card>
                        <Stack direction={{ xs: "column", sm: "row" }} spacing={2} sx={{ justifyContent: "space-between", alignItems: { sm: "center" } }}>
                            <Box>
                                <Typography variant="h6">Continue where you left off</Typography>
                                <Typography sx={{ color: "text.secondary" }}>
                                    {unfinished.targetRole || unfinished.resumeName || `Interview #${unfinished.id}`} - {unfinished.answeredQuestions}/{unfinished.totalQuestions} answered
                                </Typography>
                            </Box>
                            <Button variant="contained" startIcon={<PlayArrowIcon />} onClick={() => navigate(`/interview/${unfinished.id}`)}>
                                Resume interview
                            </Button>
                        </Stack>
                    </Card>
                )}

                <QuickPractice resumeId={(resumes.data || [])[0]?.id} />

                <Card title="Your resumes">
                    {resumes.error && <Alert severity="error">{resumes.error}</Alert>}

                    {resumes.loading && <Skeleton variant="rounded" height={64} />}

                    {!resumes.loading && !resumes.error && (resumes.data || []).length === 0 && (
                        <Stack spacing={1.5} sx={{ alignItems: "flex-start" }}>
                            <Typography sx={{ color: "text.secondary" }}>
                                No resumes yet. Upload one and we will build a tailored interview from it.
                            </Typography>
                            <Button variant="contained" component={RouterLink} to="/upload">
                                Upload your first resume
                            </Button>
                        </Stack>
                    )}

                    <Stack spacing={1.5}>
                        {(resumes.data || []).map((resume) => (
                            <Stack
                                key={resume.id}
                                direction={{ xs: "column", sm: "row" }}
                                spacing={1.5}
                                sx={{ alignItems: { sm: "center" }, justifyContent: "space-between", p: 1.5, border: 1, borderColor: "divider", borderRadius: 3 }}
                            >
                                <Stack direction="row" spacing={1.5} sx={{ alignItems: "center", minWidth: 0 }}>
                                    <DescriptionIcon color="primary" />
                                    <Box sx={{ minWidth: 0 }}>
                                        <Typography noWrap sx={{ fontWeight: 700 }}>
                                            {resume.fileName}
                                        </Typography>
                                        <Typography variant="body2" sx={{ color: "text.secondary" }}>
                                            Uploaded {formatDate(resume.uploadedAt)}
                                            {resume.experience != null && ` - ${resume.experience} yrs experience`}
                                        </Typography>
                                    </Box>
                                </Stack>
                                <Stack direction="row" spacing={1} sx={{ alignItems: "center" }}>
                                    <Chip size="small" label="Analysis" component={RouterLink} to={`/analysis/${resume.id}`} clickable variant="outlined" />
                                    <Button size="small" variant="contained" component={RouterLink} to={`/configure/${resume.id}`}>
                                        Start interview
                                    </Button>
                                    <Tooltip title="Delete resume">
                                        <IconButton size="small" aria-label={`Delete ${resume.fileName}`} onClick={() => setToDelete(resume)}>
                                            <DeleteOutlineIcon fontSize="small" />
                                        </IconButton>
                                    </Tooltip>
                                </Stack>
                            </Stack>
                        ))}
                    </Stack>
                </Card>
            </Stack>

            <ConfirmDialog
                open={Boolean(toDelete)}
                title="Delete this resume?"
                text="The resume and every interview created from it will be removed permanently."
                busy={deleting}
                onConfirm={confirmDelete}
                onClose={() => setToDelete(null)}
            />
        </PageShell>
    );
}
