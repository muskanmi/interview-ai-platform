package com.interviewai.interview.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class InterviewHistoryDTO {

    private Integer questionNumber;

    private String question;

    private String topic;

    private String answer;

    private Integer score;

    private Integer accuracyScore;

    private Integer depthScore;

    private Integer clarityScore;

    private String feedback;

    private List<String> improvements;

    private String idealAnswer;

    private Integer durationSeconds;

    private String followupQuestion;

    private String followupAnswer;

    private Integer followupScore;

    private String followupFeedback;
}
