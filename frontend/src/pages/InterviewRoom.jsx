import { useCallback, useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import SpeechRecognition, { useSpeechRecognition } from "react-speech-recognition";
import {
    Alert,
    Box,
    Button,
    Chip,
    CircularProgress,
    LinearProgress,
    Paper,
    Stack,
    TextField,
    Typography,
} from "@mui/material";
import MicIcon from "@mui/icons-material/Mic";
import StopIcon from "@mui/icons-material/Stop";

import interviewApi, { errorMessage } from "../api/interviewApi";
import EvaluationCard from "../components/EvaluationCard";
import { PageShell } from "../components/ui";

const formatTime = (seconds) =>
    `${String(Math.floor(seconds / 60)).padStart(2, "0")}:${String(seconds % 60).padStart(2, "0")}`;

export default function InterviewRoom() {
    const { sessionId } = useParams();
    const navigate = useNavigate();

    const [question, setQuestion] = useState(null);
    const [answer, setAnswer] = useState("");
    const [evaluation, setEvaluation] = useState(null);
    const [followup, setFollowup] = useState(null); // { followupId, question }
    const [followupAnswer, setFollowupAnswer] = useState("");
    const [followupEvaluation, setFollowupEvaluation] = useState(null);
    const [finished, setFinished] = useState(false);
    const [loading, setLoading] = useState(true);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState("");
    const [elapsed, setElapsed] = useState(0);

    const startedAt = useRef(0);

    const { transcript, listening, resetTranscript, browserSupportsSpeechRecognition } =
        useSpeechRecognition();

    const fetchQuestion = useCallback(
        () =>
            interviewApi
                .get(`/api/interviews/${sessionId}/question`)
                .then((response) => ({ question: response.data }))
                .catch((err) =>
                    err.response?.status === 409
                        ? { finished: true }
                        : { error: errorMessage(err, "Could not load the question.") }
                ),
        [sessionId]
    );

    const applyQuestion = useCallback((result) => {
        if (result.question) {
            startedAt.current = Date.now();
            setQuestion(result.question);
            setError("");
        } else if (result.finished) {
            setFinished(true);
        } else {
            setError(result.error);
        }

        setLoading(false);
    }, []);

    useEffect(() => {
        let active = true;

        fetchQuestion().then((result) => {
            if (active) {
                applyQuestion(result);
            }
        });

        return () => {
            active = false;
        };
    }, [fetchQuestion, applyQuestion]);

    // Question timer: counts while the user is answering.
    useEffect(() => {
        if (!question || evaluation) {
            return undefined;
        }

        const timer = setInterval(
            () => setElapsed(Math.round((Date.now() - startedAt.current) / 1000)),
            1000
        );

        return () => clearInterval(timer);
    }, [question, evaluation]);

    // While dictating, the box shows the live transcript; stopping keeps it as the answer.
    const currentAnswer = listening ? transcript : answer;

    const toggleMic = () => {
        if (listening) {
            SpeechRecognition.stopListening();
            setAnswer(transcript);
        } else {
            resetTranscript();
            SpeechRecognition.startListening({ continuous: true });
        }
    };

    const submit = async () => {
        setBusy(true);
        setError("");
        SpeechRecognition.stopListening();

        try {
            const response = await interviewApi.post(`/api/interviews/${sessionId}/answer`, {
                answer: currentAnswer,
                durationSeconds: Math.round((Date.now() - startedAt.current) / 1000),
            });

            setEvaluation(response.data);
        } catch (err) {
            setError(errorMessage(err, "Could not evaluate your answer."));
        } finally {
            setBusy(false);
        }
    };

    const askFollowup = async () => {
        setBusy(true);
        setError("");

        try {
            const response = await interviewApi.post(`/api/interviews/${sessionId}/followup`);

            setFollowup(response.data);
        } catch (err) {
            setError(errorMessage(err, "Could not generate a follow-up question."));
        } finally {
            setBusy(false);
        }
    };

    const submitFollowup = async () => {
        setBusy(true);
        setError("");

        try {
            const response = await interviewApi.post(
                `/api/interviews/followup/${followup.followupId}/answer`,
                { answer: followupAnswer }
            );

            setFollowupEvaluation(response.data);
        } catch (err) {
            setError(errorMessage(err, "Could not evaluate your follow-up answer."));
        } finally {
            setBusy(false);
        }
    };

    const next = async () => {
        setAnswer("");
        setEvaluation(null);
        setFollowup(null);
        setFollowupAnswer("");
        setFollowupEvaluation(null);
        setElapsed(0);
        resetTranscript();
        startedAt.current = Date.now();
        setLoading(true);
        applyQuestion(await fetchQuestion());
    };

    const finish = async () => {
        setBusy(true);
        setError("");

        try {
            await interviewApi.post(`/api/interviews/${sessionId}/complete`);
            navigate(`/dashboard/${sessionId}`, { replace: true });
        } catch (err) {
            setError(errorMessage(err, "Could not finish the interview."));
            setBusy(false);
        }
    };

    if (loading) {
        return (
            <Box sx={{ minHeight: "60vh", display: "grid", placeItems: "center" }}>
                <CircularProgress />
            </Box>
        );
    }

    const lastQuestion = evaluation && !evaluation.nextQuestionAvailable;
    const progress = question ? ((question.questionNumber - (evaluation ? 0 : 1)) / question.totalQuestions) * 100 : 100;

    return (
        <PageShell maxWidth="md">
            <Box>
                <Stack direction="row" sx={{ justifyContent: "space-between", alignItems: "center", mb: 2 }}>
                    <Typography variant="h5" sx={{ fontWeight: 800 }}>
                        {finished ? "Interview complete" : `Question ${question?.questionNumber} of ${question?.totalQuestions}`}
                    </Typography>

                    <Stack direction="row" spacing={1} sx={{ alignItems: "center" }}>
                        {!finished && <Chip label={formatTime(elapsed)} variant="outlined" />}
                        <Button color="inherit" variant="outlined" size="small" onClick={finish} disabled={busy}>
                            End interview
                        </Button>
                    </Stack>
                </Stack>

                <LinearProgress variant="determinate" value={Math.max(0, Math.min(100, progress))} sx={{ mb: 3, height: 8, borderRadius: 4 }} />

                {error && (
                    <Alert severity="error" sx={{ mb: 2 }}>
                        {error}
                    </Alert>
                )}

                {finished && (
                    <Paper variant="outlined" sx={{ p: 4, borderRadius: 4, textAlign: "center" }}>
                        <Typography variant="h6" gutterBottom>
                            You have answered every question.
                        </Typography>
                        <Button variant="contained" size="large" onClick={finish} disabled={busy}>
                            See my results
                        </Button>
                    </Paper>
                )}

                {!finished && question && (
                    <Stack spacing={3}>
                        <Paper variant="outlined" sx={{ p: 4, borderRadius: 4 }}>
                            <Stack direction="row" spacing={1} sx={{ mb: 2 }}>
                                {question.topic && <Chip size="small" label={question.topic} />}
                                {question.difficulty && <Chip size="small" variant="outlined" label={question.difficulty} />}
                            </Stack>

                            <Typography variant="h5" sx={{ fontWeight: 700 }}>
                                {question.question}
                            </Typography>
                        </Paper>

                        {!evaluation && (
                            <Paper variant="outlined" sx={{ p: 3, borderRadius: 4 }}>
                                <TextField
                                    fullWidth
                                    multiline
                                    minRows={6}
                                    label="Your answer"
                                    value={currentAnswer}
                                    onChange={(event) => setAnswer(event.target.value)}
                                    disabled={listening}
                                    helperText={`${currentAnswer.length}/5000`}
                                    slotProps={{ htmlInput: { maxLength: 5000 } }}
                                />

                                <Stack direction="row" spacing={2} sx={{ mt: 2 }}>
                                    <Button variant="contained" size="large" onClick={submit} disabled={busy || currentAnswer.trim().length < 5}>
                                        {busy ? "Evaluating..." : "Submit answer"}
                                    </Button>

                                    {browserSupportsSpeechRecognition && (
                                        <Button
                                            variant="outlined"
                                            color={listening ? "error" : "primary"}
                                            startIcon={listening ? <StopIcon /> : <MicIcon />}
                                            onClick={toggleMic}
                                        >
                                            {listening ? "Stop dictation" : "Dictate"}
                                        </Button>
                                    )}
                                </Stack>
                            </Paper>
                        )}

                        {evaluation && <EvaluationCard evaluation={evaluation} />}

                        {evaluation && !followup && (
                            <Stack direction="row" spacing={2}>
                                <Button variant="outlined" onClick={askFollowup} disabled={busy}>
                                    {busy ? "Thinking..." : "Ask me a follow-up"}
                                </Button>

                                {lastQuestion ? (
                                    <Button variant="contained" onClick={finish} disabled={busy}>
                                        Finish and view results
                                    </Button>
                                ) : (
                                    <Button variant="contained" onClick={next} disabled={busy}>
                                        Next question
                                    </Button>
                                )}
                            </Stack>
                        )}

                        {followup && (
                            <Paper variant="outlined" sx={{ p: 3, borderRadius: 4 }}>
                                <Typography variant="overline">Follow-up</Typography>
                                <Typography variant="h6" sx={{ fontWeight: 700, mb: 2 }}>
                                    {followup.question}
                                </Typography>

                                {!followupEvaluation ? (
                                    <>
                                        <TextField
                                            fullWidth
                                            multiline
                                            minRows={4}
                                            label="Your follow-up answer"
                                            value={followupAnswer}
                                            onChange={(event) => setFollowupAnswer(event.target.value)}
                                        />
                                        <Button
                                            sx={{ mt: 2 }}
                                            variant="contained"
                                            onClick={submitFollowup}
                                            disabled={busy || followupAnswer.trim().length < 5}
                                        >
                                            {busy ? "Evaluating..." : "Submit follow-up"}
                                        </Button>
                                    </>
                                ) : (
                                    <>
                                        <EvaluationCard evaluation={followupEvaluation} />
                                        <Stack direction="row" sx={{ mt: 2 }}>
                                            {lastQuestion ? (
                                                <Button variant="contained" onClick={finish} disabled={busy}>
                                                    Finish and view results
                                                </Button>
                                            ) : (
                                                <Button variant="contained" onClick={next} disabled={busy}>
                                                    Next question
                                                </Button>
                                            )}
                                        </Stack>
                                    </>
                                )}
                            </Paper>
                        )}
                    </Stack>
                )}
            </Box>
        </PageShell>
    );
}
