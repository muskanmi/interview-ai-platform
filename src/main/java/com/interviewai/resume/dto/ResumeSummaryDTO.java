package com.interviewai.resume.dto;

import java.time.LocalDateTime;

/** A previously uploaded resume, without its full text. */
public record ResumeSummaryDTO(
        Long id,
        String fileName,
        String candidateName,
        Double experience,
        LocalDateTime uploadedAt
) {
}
