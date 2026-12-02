package com.interviewai.ai.dto;

import java.util.List;

/** Model reply for question generation. */
public record GeneratedQuestionsDTO(List<GeneratedQuestionDTO> questions) {
}
