import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Box, Chip, Stack, Typography } from "@mui/material";
import BoltIcon from "@mui/icons-material/Bolt";

import interviewApi, { errorMessage } from "../api/interviewApi";
import { Card } from "./ui";
import useToast from "../useToast";

const TOPICS = ["Data structures", "System design", "SQL", "Java", "JavaScript", "React", "Spring Boot", "Behavioural"];

/** One click starts a short, 3 question interview on a single topic using the latest resume. */
export default function QuickPractice({ resumeId }) {
    const navigate = useNavigate();
    const toast = useToast();
    const [starting, setStarting] = useState("");

    if (!resumeId) {
        return null;
    }

    const start = async (topic) => {
        setStarting(topic);

        try {
            const behavioural = topic === "Behavioural";
            const response = await interviewApi.post(`/api/interviews/start/${resumeId}`, {
                targetRole: `${topic} practice`,
                interviewType: behavioural ? "BEHAVIORAL" : "TECHNICAL",
                difficulty: "MEDIUM",
                questionCount: 3,
                jobDescription: `Ask only about ${topic}. Keep the questions focused on this single topic.`,
            });

            navigate(`/setup/${response.data.sessionId || response.data.id}`);
        } catch (err) {
            toast.error(errorMessage(err));
            setStarting("");
        }
    };

    return (
        <Card title="Quick practice">
            <Typography sx={{ color: "text.secondary", mb: 2 }}>
                Three focused questions on one topic - about five minutes.
            </Typography>
            <Box>
                <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: "wrap" }}>
                    {TOPICS.map((topic) => (
                        <Chip
                            key={topic}
                            icon={<BoltIcon />}
                            label={starting === topic ? "Starting..." : topic}
                            clickable
                            color="primary"
                            variant="outlined"
                            disabled={Boolean(starting)}
                            onClick={() => start(topic)}
                        />
                    ))}
                </Stack>
            </Box>
        </Card>
    );
}
