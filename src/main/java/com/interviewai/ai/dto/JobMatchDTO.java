package com.interviewai.ai.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.List;

/** How well a resume fits a job description, ATS style. */
public record JobMatchDTO(
        Integer matchScore,

        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<String> matchedKeywords,

        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<String> missingKeywords,

        String summary,

        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<String> suggestions
) {
}
