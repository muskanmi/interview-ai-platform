package com.interviewai.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AnswerRequestDTO {

    @NotBlank(message = "Answer must not be empty")
    @Size(max = 5000, message = "Answer must be at most 5000 characters")
    private String answer;

    /** How long the candidate took to answer, measured by the client. */
    private Integer durationSeconds;
}
