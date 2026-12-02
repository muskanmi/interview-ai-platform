package com.interviewai.interview.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.List;

/**
 * Rubric evaluation of one answer. The model fills in the three criterion
 * scores, feedback, tips and a model answer; {@code score} is computed by the
 * application from the criteria, and the remaining fields describe progress.
 */
@Data
public class AnswerEvaluationDTO {

    private Integer score;

    private Integer accuracyScore;

    private Integer depthScore;

    private Integer clarityScore;

    private String feedback;

    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> improvements;

    private String idealAnswer;

    private Boolean questionCompleted;

    private Boolean nextQuestionAvailable;

    private Integer currentQuestionIndex;
}
