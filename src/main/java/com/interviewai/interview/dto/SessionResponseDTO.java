package com.interviewai.interview.dto;

import java.time.LocalDateTime;

/**
 * Returned when an interview starts. {@code id} and {@code sessionId} carry the
 * same value; the frontend reads either one.
 */
public record SessionResponseDTO(
        Long id,
        Long sessionId,
        Long resumeId,
        String targetRole,
        String experienceLevel,
        String interviewType,
        String difficulty,
        Integer totalQuestions,
        LocalDateTime startedAt,
        Boolean completed
) {
}
