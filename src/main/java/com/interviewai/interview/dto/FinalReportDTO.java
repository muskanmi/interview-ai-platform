package com.interviewai.interview.dto;

import java.time.LocalDateTime;
import java.util.List;

/** The stored interview report in the shape the frontend renders. */
public record FinalReportDTO(
        Long sessionId,
        Double averageScore,
        String performanceLevel,
        String technicalLevel,
        String communicationLevel,
        String hiringRecommendation,
        String overallSummary,
        List<String> strengths,
        List<String> weaknesses,
        List<String> recommendations,
        List<SkillScoreDTO> skillBreakdown,
        String targetRole,
        String interviewType,
        String difficulty,
        LocalDateTime createdAt
) {
}
