import { Link as RouterLink, useParams } from "react-router-dom";
import { Box, Button, Chip, Skeleton, Stack, Typography } from "@mui/material";
import ErrorOutlinedIcon from "@mui/icons-material/ErrorOutlined";
import LightbulbIcon from "@mui/icons-material/Lightbulb";
import PlayArrowIcon from "@mui/icons-material/PlayArrow";
import ThumbUpAltIcon from "@mui/icons-material/ThumbUpAlt";

import useFetch from "../hooks/useFetch";
import { BulletList, Card, PageHeader, PageShell } from "../components/ui";

function Section({ icon, title, color, children }) {
    return (
        <Card sx={{ borderTop: 3, borderTopColor: color }}>
            <Stack direction="row" spacing={1} sx={{ alignItems: "center", mb: 1.5, color }}>
                {icon}
                <Typography variant="h6" sx={{ color: "text.primary" }}>
                    {title}
                </Typography>
            </Stack>
            {children}
        </Card>
    );
}

function Loading() {
    return (
        <Stack spacing={2}>
            <Typography sx={{ color: "text.secondary" }}>Reading your resume with AI...</Typography>
            {[0, 1, 2].map((item) => (
                <Skeleton key={item} variant="rounded" height={150} />
            ))}
        </Stack>
    );
}

/** AI review of the uploaded resume. */
export default function ResumeAnalysis() {
    const { resumeId } = useParams();
    const { data, loading, error, reload } = useFetch(`/api/resumes/${resumeId}/analysis`);

    return (
        <PageShell maxWidth="md">
            <PageHeader
                title="Resume analysis"
                subtitle="What a recruiter and an ATS are likely to notice."
                actions={
                    <Button variant="contained" startIcon={<PlayArrowIcon />} component={RouterLink} to={`/configure/${resumeId}`}>
                        Set up mock interview
                    </Button>
                }
            />

            {loading && <Loading />}

            {error && (
                <Card>
                    <Typography gutterBottom sx={{ color: "error" }}>
                        {error}
                    </Typography>
                    <Button onClick={reload}>Try again</Button>
                </Card>
            )}

            {data && (
                <Stack spacing={2.5}>
                    <Section icon={<ThumbUpAltIcon />} title="Strengths" color="#10b981">
                        <BulletList items={data.strengths} empty="No strengths were identified." />
                    </Section>

                    <Section icon={<ErrorOutlinedIcon />} title="Weaknesses" color="#f59e0b">
                        <BulletList items={data.weaknesses} empty="No weaknesses were identified." />
                    </Section>

                    <Section icon={<ErrorOutlinedIcon />} title="Missing skills" color="#ef4444">
                        {data.missingSkills?.length ? (
                            <Box sx={{ display: "flex", flexWrap: "wrap", gap: 1 }}>
                                {data.missingSkills.map((skill) => (
                                    <Chip key={skill} label={skill} color="error" variant="outlined" />
                                ))}
                            </Box>
                        ) : (
                            <Typography sx={{ color: "text.secondary" }}>No missing skills were identified.</Typography>
                        )}
                    </Section>

                    <Section icon={<LightbulbIcon />} title="Suggestions" color="#6366f1">
                        <BulletList items={data.suggestions} empty="No suggestions." />
                    </Section>

                    <Button
                        variant="contained"
                        size="large"
                        startIcon={<PlayArrowIcon />}
                        component={RouterLink}
                        to={`/configure/${resumeId}`}
                    >
                        Set up mock interview
                    </Button>
                </Stack>
            )}
        </PageShell>
    );
}
