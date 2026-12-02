package com.interviewai.interview.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class InterviewDashboardDTO {

    private Integer answeredQuestions;

    private Integer totalQuestions;

    private Double averageScore;

    private String performanceLevel;

    private Boolean completed;

    private String targetRole;

    private String interviewType;

    private String difficulty;

    private List<SkillScoreDTO> skillBreakdown;
}
