package com.interviewai.interview.dto;

import java.time.LocalDateTime;

/** One row of the "My interviews" list. */
public record InterviewSummaryDTO(
        Long id,
        Long resumeId,
        String resumeName,
        String targetRole,
        String interviewType,
        String difficulty,
        LocalDateTime startedAt,
        Boolean completed,
        int answeredQuestions,
        int totalQuestions,
        Double averageScore
) {
}
