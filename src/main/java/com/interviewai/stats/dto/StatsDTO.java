package com.interviewai.stats.dto;

import com.interviewai.interview.dto.SkillScoreDTO;

import java.util.List;

/** Everything the dashboard and progress pages need in one call. */
public record StatsDTO(
        int totalInterviews,
        int completedInterviews,
        int totalAnswers,
        Double averageScore,
        Double bestScore,
        int streakDays,
        List<TrendPointDTO> trend,
        List<SkillScoreDTO> strongestTopics,
        List<SkillScoreDTO> weakestTopics,
        List<BadgeDTO> badges
) {
}
