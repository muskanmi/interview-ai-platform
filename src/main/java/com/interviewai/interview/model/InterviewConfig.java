package com.interviewai.interview.model;

import com.interviewai.interview.dto.StartInterviewRequest;
import com.interviewai.interview.entity.InterviewSession;

/**
 * Normalised settings for one interview. Free-text fields are cleaned here
 * because they are placed into LLM prompts.
 */
public record InterviewConfig(
        String targetRole,
        String experienceLevel,
        InterviewType interviewType,
        Difficulty difficulty,
        int questionCount,
        String jobDescription
) {

    public static final int DEFAULT_QUESTION_COUNT = 8;
    public static final int MIN_QUESTION_COUNT = 3;
    public static final int MAX_QUESTION_COUNT = 15;

    private static final int MAX_JOB_DESCRIPTION = 6000;

    /** Builds a config from a start request; every field is optional. */
    public static InterviewConfig from(StartInterviewRequest request) {
        if (request == null) {
            return new InterviewConfig(
                    "", "", InterviewType.MIXED, Difficulty.MEDIUM, DEFAULT_QUESTION_COUNT, "");
        }

        int count = request.questionCount() == null
                ? DEFAULT_QUESTION_COUNT
                : Math.max(MIN_QUESTION_COUNT, Math.min(MAX_QUESTION_COUNT, request.questionCount()));

        return new InterviewConfig(
                singleLine(request.targetRole(), 100),
                singleLine(request.experienceLevel(), 40),
                request.interviewType() == null ? InterviewType.MIXED : request.interviewType(),
                request.difficulty() == null ? Difficulty.MEDIUM : request.difficulty(),
                count,
                multiLine(request.jobDescription(), MAX_JOB_DESCRIPTION)
        );
    }

    /** Rebuilds the config of a stored session (older rows may lack fields). */
    public static InterviewConfig fromSession(InterviewSession session) {
        int count = session.getTotalQuestions() == null
                ? DEFAULT_QUESTION_COUNT
                : session.getTotalQuestions();

        return new InterviewConfig(
                singleLine(session.getTargetRole(), 100),
                singleLine(session.getExperienceLevel(), 40),
                InterviewType.fromString(session.getInterviewType(), InterviewType.MIXED),
                Difficulty.fromString(session.getDifficulty(), Difficulty.MEDIUM),
                count,
                multiLine(session.getJobDescription(), MAX_JOB_DESCRIPTION)
        );
    }

    public boolean hasJobDescription() {
        return jobDescription != null && !jobDescription.isBlank();
    }

    /** Collapses whitespace and strips characters that could break out of a prompt. */
    static String singleLine(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String cleaned = value
                .replaceAll("[<>\"`]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return cleaned.length() > maxLength ? cleaned.substring(0, maxLength) : cleaned;
    }

    static String multiLine(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String cleaned = value.replace("<", " ").replace(">", " ").trim();
        return cleaned.length() > maxLength ? cleaned.substring(0, maxLength) : cleaned;
    }
}
