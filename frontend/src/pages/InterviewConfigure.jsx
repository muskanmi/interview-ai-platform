import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import {
    Alert,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    LinearProgress,
    MenuItem,
    Slider,
    Stack,
    TextField,
    Typography,
} from "@mui/material";

import interviewApi, { errorMessage } from "../api/interviewApi";

const TYPES = [
    { value: "MIXED", label: "Mixed" },
    { value: "TECHNICAL", label: "Technical" },
    { value: "BEHAVIORAL", label: "Behavioural" },
    { value: "SYSTEM_DESIGN", label: "System design" },
];

const LEVELS = ["Intern", "Junior", "Mid-level", "Senior", "Lead"];
const DIFFICULTIES = ["EASY", "MEDIUM", "HARD"];

function KeywordList({ title, items, color }) {
    if (!items?.length) {
        return null;
    }

    return (
        <Box sx={{ mt: 1 }}>
            <Typography variant="body2" fontWeight={700}>
                {title}
            </Typography>
            <Stack direction="row" flexWrap="wrap" gap={0.5} sx={{ mt: 0.5 }}>
                {items.map((item) => (
                    <Chip key={item} size="small" label={item} color={color} variant="outlined" />
                ))}
            </Stack>
        </Box>
    );
}

/** Lets the candidate choose what kind of interview to run before it starts. */
export default function InterviewConfigure() {
    const { resumeId } = useParams();
    const navigate = useNavigate();

    const [form, setForm] = useState({
        targetRole: "",
        experienceLevel: "Mid-level",
        interviewType: "MIXED",
        difficulty: "MEDIUM",
        questionCount: 8,
        jobDescription: "",
    });
    const [match, setMatch] = useState(null);
    const [busy, setBusy] = useState("");
    const [error, setError] = useState("");

    const update = (field) => (event) => setForm({ ...form, [field]: event.target.value });

    const checkMatch = async () => {
        setBusy("match");
        setError("");

        try {
            const response = await interviewApi.post(`/api/resumes/${resumeId}/job-match`, {
                jobDescription: form.jobDescription,
            });

            setMatch(response.data);
        } catch (err) {
            setError(errorMessage(err, "Could not compare your resume with the job description."));
        } finally {
            setBusy("");
        }
    };

    const start = async () => {
        setBusy("start");
        setError("");

        try {
            const payload = { ...form };

            if (!payload.jobDescription.trim()) {
                delete payload.jobDescription;
            }

            const response = await interviewApi.post(`/api/interviews/start/${resumeId}`, payload);

            navigate(`/setup/${response.data.sessionId || response.data.id}`);
        } catch (err) {
            setError(errorMessage(err, "Could not start the interview."));
            setBusy("");
        }
    };

    const hasJd = form.jobDescription.trim().length >= 30;

    return (
        <Box
            sx={{
                minHeight: "100vh",
                background: "linear-gradient(135deg,#0f172a,#312e81)",
                display: "grid",
                placeItems: "center",
                p: { xs: 2, md: 4 },
            }}
        >
            <Card sx={{ width: "100%", maxWidth: 860, borderRadius: 5 }} elevation={12}>
                <CardContent sx={{ p: { xs: 3, md: 5 } }}>
                    <Typography variant="h4" fontWeight={800} gutterBottom>
                        Set up your interview
                    </Typography>

                    <Typography color="text.secondary" sx={{ mb: 3 }}>
                        Questions are generated from your resume and tuned to the role you choose. Paste a job
                        description to make them specific to that job.
                    </Typography>

                    <Stack spacing={3}>
                        {error && <Alert severity="error">{error}</Alert>}

                        <TextField
                            label="Target role"
                            placeholder="e.g. Backend Engineer"
                            value={form.targetRole}
                            onChange={update("targetRole")}
                            slotProps={{ htmlInput: { maxLength: 100 } }}
                        />

                        <Stack direction={{ xs: "column", sm: "row" }} spacing={2}>
                            <TextField select fullWidth label="Experience level" value={form.experienceLevel} onChange={update("experienceLevel")}>
                                {LEVELS.map((level) => (
                                    <MenuItem key={level} value={level}>
                                        {level}
                                    </MenuItem>
                                ))}
                            </TextField>

                            <TextField select fullWidth label="Interview type" value={form.interviewType} onChange={update("interviewType")}>
                                {TYPES.map((type) => (
                                    <MenuItem key={type.value} value={type.value}>
                                        {type.label}
                                    </MenuItem>
                                ))}
                            </TextField>

                            <TextField select fullWidth label="Difficulty" value={form.difficulty} onChange={update("difficulty")}>
                                {DIFFICULTIES.map((level) => (
                                    <MenuItem key={level} value={level}>
                                        {level.charAt(0) + level.slice(1).toLowerCase()}
                                    </MenuItem>
                                ))}
                            </TextField>
                        </Stack>

                        <Box>
                            <Typography gutterBottom>Number of questions: {form.questionCount}</Typography>
                            <Slider
                                value={form.questionCount}
                                min={3}
                                max={15}
                                step={1}
                                marks
                                onChange={(_, value) => setForm({ ...form, questionCount: value })}
                            />
                        </Box>

                        <TextField
                            label="Job description (optional)"
                            multiline
                            minRows={5}
                            value={form.jobDescription}
                            onChange={update("jobDescription")}
                            helperText="Paste the job posting to tailor the questions and see how well your resume matches."
                            slotProps={{ htmlInput: { maxLength: 8000 } }}
                        />

                        {hasJd && (
                            <Box>
                                <Button variant="outlined" onClick={checkMatch} disabled={busy !== ""}>
                                    {busy === "match" ? "Checking..." : "Check resume match"}
                                </Button>

                                {match && (
                                    <Box sx={{ mt: 2, p: 2, borderRadius: 2, bgcolor: "action.hover" }}>
                                        <Stack direction="row" justifyContent="space-between">
                                            <Typography fontWeight={700}>Match score</Typography>
                                            <Typography fontWeight={800}>{match.matchScore}%</Typography>
                                        </Stack>
                                        <LinearProgress
                                            variant="determinate"
                                            value={match.matchScore}
                                            color={match.matchScore >= 70 ? "success" : match.matchScore >= 40 ? "warning" : "error"}
                                            sx={{ height: 8, borderRadius: 4, my: 1 }}
                                        />
                                        <Typography variant="body2">{match.summary}</Typography>
                                        <KeywordList title="Matched keywords" items={match.matchedKeywords} color="success" />
                                        <KeywordList title="Missing keywords" items={match.missingKeywords} color="error" />
                                        <KeywordList title="Suggestions" items={match.suggestions} />
                                    </Box>
                                )}
                            </Box>
                        )}

                        <Button variant="contained" size="large" onClick={start} disabled={busy !== ""}>
                            {busy === "start" ? "Preparing your questions..." : "Start interview"}
                        </Button>
                    </Stack>
                </CardContent>
            </Card>
        </Box>
    );
}
