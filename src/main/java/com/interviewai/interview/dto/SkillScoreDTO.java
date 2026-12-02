package com.interviewai.interview.dto;

/** Average score for one topic across the questions that covered it. */
public record SkillScoreDTO(String skill, double averageScore, int questionCount) {
}
