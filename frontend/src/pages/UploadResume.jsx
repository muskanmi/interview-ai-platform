import { useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Alert, Box, Button, LinearProgress, Paper, Stack, Typography } from "@mui/material";
import CheckCircleIcon from "@mui/icons-material/CheckCircle";
import CloudUploadIcon from "@mui/icons-material/CloudUpload";
import DescriptionIcon from "@mui/icons-material/Description";
import TuneIcon from "@mui/icons-material/Tune";
import RecordVoiceOverIcon from "@mui/icons-material/RecordVoiceOver";

import { errorMessage, uploadResumeApi } from "../api/interviewApi";
import { useAuth } from "../auth/AuthContext";
import { Card, PageHeader, PageShell } from "../components/ui";

const MAX_BYTES = 5 * 1024 * 1024;

const STEPS = [
    { icon: <CloudUploadIcon />, title: "Upload your resume", text: "We read the PDF and show strengths, gaps and ATS tips." },
    { icon: <TuneIcon />, title: "Choose your interview", text: "Pick the role, level, type, difficulty and paste a job description." },
    { icon: <RecordVoiceOverIcon />, title: "Practise and improve", text: "Answer by typing or speaking and get scored feedback instantly." },
];

const formatSize = (bytes) => (bytes > 1024 * 1024 ? `${(bytes / 1024 / 1024).toFixed(1)} MB` : `${Math.round(bytes / 1024)} KB`);

export default function UploadResume() {
    const { user } = useAuth();
    const navigate = useNavigate();
    const inputRef = useRef(null);

    const [file, setFile] = useState(null);
    const [dragging, setDragging] = useState(false);
    const [progress, setProgress] = useState(0);
    const [uploading, setUploading] = useState(false);
    const [error, setError] = useState("");

    const choose = (selected) => {
        setError("");

        if (!selected) {
            return;
        }

        if (!selected.name.toLowerCase().endsWith(".pdf")) {
            setError("Please choose a PDF file.");
            return;
        }

        if (selected.size > MAX_BYTES) {
            setError("The file is larger than 5 MB.");
            return;
        }

        setFile(selected);
    };

    const onDrop = (event) => {
        event.preventDefault();
        setDragging(false);
        choose(event.dataTransfer.files?.[0]);
    };

    const upload = async () => {
        setUploading(true);
        setError("");
        setProgress(0);

        try {
            const response = await uploadResumeApi(file, setProgress);

            navigate(`/analysis/${response.data.id}`);
        } catch (err) {
            setError(errorMessage(err, "Could not read this resume. Try another PDF."));
            setUploading(false);
        }
    };

    const firstName = (user?.name || "").split(" ")[0];

    return (
        <PageShell maxWidth="md">
            <PageHeader
                title={firstName ? `Hi ${firstName}, ready to practise?` : "Ready to practise?"}
                subtitle="Upload your resume and we will turn it into a realistic interview."
            />

            <Card>
                <Box
                    role="button"
                    tabIndex={0}
                    onClick={() => !uploading && inputRef.current?.click()}
                    onKeyDown={(event) => event.key === "Enter" && !uploading && inputRef.current?.click()}
                    onDragOver={(event) => {
                        event.preventDefault();
                        setDragging(true);
                    }}
                    onDragLeave={() => setDragging(false)}
                    onDrop={onDrop}
                    sx={{
                        border: "2px dashed",
                        borderColor: dragging ? "primary.main" : "divider",
                        bgcolor: dragging ? "action.hover" : "transparent",
                        borderRadius: 3,
                        p: { xs: 4, md: 6 },
                        textAlign: "center",
                        cursor: uploading ? "default" : "pointer",
                        transition: "all .15s",
                        "&:hover": { borderColor: "primary.main" },
                    }}
                >
                    <input
                        ref={inputRef}
                        type="file"
                        accept="application/pdf,.pdf"
                        hidden
                        onChange={(event) => choose(event.target.files?.[0])}
                    />

                    {file ? (
                        <Stack spacing={1} sx={{ alignItems: "center" }}>
                            <DescriptionIcon color="primary" sx={{ fontSize: 48 }} />
                            <Typography sx={{ fontWeight: 700 }}>{file.name}</Typography>
                            <Typography variant="body2" sx={{ color: "text.secondary" }}>
                                {formatSize(file.size)} - click to choose a different file
                            </Typography>
                        </Stack>
                    ) : (
                        <Stack spacing={1} sx={{ alignItems: "center" }}>
                            <CloudUploadIcon color="primary" sx={{ fontSize: 48 }} />
                            <Typography variant="h6">Drag your resume here, or click to browse</Typography>
                            <Typography variant="body2" sx={{ color: "text.secondary" }}>
                                PDF only, up to 5 MB
                            </Typography>
                        </Stack>
                    )}
                </Box>

                {error && (
                    <Alert severity="error" sx={{ mt: 2 }}>
                        {error}
                    </Alert>
                )}

                {uploading && (
                    <Box sx={{ mt: 3 }}>
                        <LinearProgress variant={progress < 100 ? "determinate" : "indeterminate"} value={progress} sx={{ height: 8, borderRadius: 4 }} />
                        <Typography variant="body2" sx={{ color: "text.secondary", mt: 1 }}>
                            {progress < 100 ? "Uploading..." : "Analysing your resume with AI - this takes 10-20 seconds"}
                        </Typography>
                    </Box>
                )}

                <Button
                    sx={{ mt: 3 }}
                    variant="contained"
                    size="large"
                    fullWidth
                    disabled={!file || uploading}
                    onClick={upload}
                    startIcon={<CheckCircleIcon />}
                >
                    {uploading ? "Working..." : "Analyse my resume"}
                </Button>
            </Card>

            <Stack direction={{ xs: "column", md: "row" }} spacing={2} sx={{ mt: 3 }}>
                {STEPS.map((step, index) => (
                    <Paper key={step.title} variant="outlined" sx={{ p: 2.5, borderRadius: 4, flex: 1 }}>
                        <Stack direction="row" spacing={1.5} sx={{ alignItems: "center", mb: 1, color: "primary.main" }}>
                            {step.icon}
                            <Typography sx={{ fontWeight: 700, color: "text.primary" }}>
                                {index + 1}. {step.title}
                            </Typography>
                        </Stack>
                        <Typography variant="body2" sx={{ color: "text.secondary" }}>
                            {step.text}
                        </Typography>
                    </Paper>
                ))}
            </Stack>
        </PageShell>
    );
}
