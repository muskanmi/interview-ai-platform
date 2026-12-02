package com.interviewai.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Job description to compare a resume against. */
public record JobMatchRequest(
        @NotBlank(message = "Paste a job description to compare against")
        @Size(max = 8000, message = "Job description must be at most 8000 characters")
        String jobDescription
) {
}
