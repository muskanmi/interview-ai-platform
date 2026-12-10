import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import Webcam from "react-webcam";
import { Alert, Box, Button, FormControlLabel, Stack, Switch, Typography } from "@mui/material";
import CheckCircleOutlinedIcon from "@mui/icons-material/CheckCircleOutlined";
import PlayArrowIcon from "@mui/icons-material/PlayArrow";

import { Card, PageHeader, PageShell } from "../components/ui";

const TIPS = [
    "Answer out loud first, then type or dictate it - it is closer to a real interview.",
    "Use real examples: what you did, how, and the result.",
    "There is no time limit, but the timer shows how long you take.",
    "After each answer you get scores, improvements and a model answer.",
    "Ask for a follow-up on any question to go deeper.",
];

/** Short briefing before the first question, with an optional camera check. */
export default function InterviewSetup() {
    const { sessionId } = useParams();
    const navigate = useNavigate();
    const [camera, setCamera] = useState(false);
    const [cameraError, setCameraError] = useState("");

    return (
        <PageShell maxWidth="md">
            <PageHeader title="Your interview is ready" subtitle="A quick briefing, then we begin." />

            <Stack direction={{ xs: "column", md: "row" }} spacing={2.5} sx={{ alignItems: "stretch" }}>
                <Card title="Before you start" sx={{ flex: 1 }}>
                    <Stack spacing={1.5}>
                        {TIPS.map((tip) => (
                            <Stack key={tip} direction="row" spacing={1.5} sx={{ alignItems: "flex-start" }}>
                                <CheckCircleOutlinedIcon color="success" fontSize="small" sx={{ mt: 0.3 }} />
                                <Typography variant="body2">{tip}</Typography>
                            </Stack>
                        ))}
                    </Stack>
                </Card>

                <Card title="Camera check (optional)" sx={{ flex: 1 }}>
                    <FormControlLabel
                        control={<Switch checked={camera} onChange={(event) => setCamera(event.target.checked)} />}
                        label="Show my camera preview"
                    />
                    <Typography variant="caption" sx={{ color: "text.secondary", display: "block", mb: 1 }}>
                        The video stays in your browser and is never uploaded.
                    </Typography>

                    {cameraError && <Alert severity="warning">{cameraError}</Alert>}

                    {camera && !cameraError && (
                        <Box sx={{ borderRadius: 3, overflow: "hidden", bgcolor: "action.hover" }}>
                            <Webcam
                                audio={false}
                                mirrored
                                style={{ width: "100%", display: "block" }}
                                onUserMediaError={() => setCameraError("We could not access your camera. You can still continue.")}
                            />
                        </Box>
                    )}
                </Card>
            </Stack>

            <Button
                sx={{ mt: 3 }}
                variant="contained"
                size="large"
                startIcon={<PlayArrowIcon />}
                onClick={() => navigate(`/interview/${sessionId}`)}
            >
                Begin interview
            </Button>
        </PageShell>
    );
}
