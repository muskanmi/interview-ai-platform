package com.interviewai.interview.dto;

import com.interviewai.interview.model.Difficulty;
import com.interviewai.interview.model.InterviewType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/** Optional settings for a new interview. Anything left out gets a sensible default. */
public record StartInterviewRequest(

        @Size(max = 100, message = "Target role must be at most 100 characters")
        String targetRole,

        @Size(max = 40, message = "Experience level must be at most 40 characters")
        String experienceLevel,

        InterviewType interviewType,

        Difficulty difficulty,

        @Min(value = 3, message = "Choose at least 3 questions")
        @Max(value = 15, message = "Choose at most 15 questions")
        Integer questionCount,

        @Size(max = 8000, message = "Job description must be at most 8000 characters")
        String jobDescription
) {
}
