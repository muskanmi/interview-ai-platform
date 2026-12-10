package com.interviewai.stats.service;

import com.interviewai.interview.dto.SkillScoreDTO;
import com.interviewai.interview.util.ScoreCalculator;
import com.interviewai.interview.util.SkillBreakdownCalculator;
import com.interviewai.interview.util.SkillBreakdownCalculator.ScoredTopic;
import com.interviewai.stats.dto.BadgeDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Pure functions behind the stats endpoint, kept free of Spring so they are easy to test. */
public final class StatsCalculator {

    private StatsCalculator() {
    }

    /** Number of consecutive days, ending today or yesterday, with at least one answer. */
    public static int streakDays(Collection<LocalDate> activeDays, LocalDate today) {

        Set<LocalDate> days = new TreeSet<>(activeDays);

        LocalDate cursor = days.contains(today) ? today : today.minusDays(1);

        int streak = 0;

        while (days.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }

        return streak;
    }

    /** Lowest average first; topics need at least {@code minAnswers} answers to count. */
    public static List<SkillScoreDTO> weakest(List<ScoredTopic> entries, int limit, int minAnswers) {
        return SkillBreakdownCalculator.compute(entries).stream()
                .filter(skill -> skill.questionCount() >= minAnswers)
                .sorted(Comparator.comparingDouble(SkillScoreDTO::averageScore))
                .limit(limit)
                .toList();
    }

    public static List<SkillScoreDTO> strongest(List<ScoredTopic> entries, int limit, int minAnswers) {
        return SkillBreakdownCalculator.compute(entries).stream()
                .filter(skill -> skill.questionCount() >= minAnswers)
                .sorted(Comparator.comparingDouble(SkillScoreDTO::averageScore).reversed())
                .limit(limit)
                .toList();
    }

    public static List<BadgeDTO> badges(
            int completedInterviews,
            int streakDays,
            double bestInterviewScore,
            List<Double> chronologicalScores,
            List<SkillScoreDTO> topics) {

        boolean improver = false;
        if (chronologicalScores.size() >= 3) {
            double first = chronologicalScores.get(0);
            double last = chronologicalScores.get(chronologicalScores.size() - 1);
            improver = last - first >= 10;
        }

        boolean topicMaster = topics.stream()
                .anyMatch(topic -> topic.questionCount() >= 3 && topic.averageScore() >= 85);

        List<BadgeDTO> badges = new ArrayList<>();
        badges.add(new BadgeDTO("first-steps", "First steps", "Complete your first interview", completedInterviews >= 1));
        badges.add(new BadgeDTO("regular", "Regular", "Complete 5 interviews", completedInterviews >= 5));
        badges.add(new BadgeDTO("veteran", "Veteran", "Complete 15 interviews", completedInterviews >= 15));
        badges.add(new BadgeDTO("high-scorer", "High scorer", "Average 80 or more in an interview", bestInterviewScore >= 80));
        badges.add(new BadgeDTO("streak-3", "On a roll", "Practice 3 days in a row", streakDays >= 3));
        badges.add(new BadgeDTO("streak-7", "Unstoppable", "Practice 7 days in a row", streakDays >= 7));
        badges.add(new BadgeDTO("topic-master", "Topic master", "Average 85+ across 3 answers in one topic", topicMaster));
        badges.add(new BadgeDTO("improver", "Improver", "Raise your interview score by 10 points", improver));
        return badges;
    }

    public static double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }

    public static Double averageOrNull(Collection<Integer> scores) {
        return scores.isEmpty() ? null : round1(ScoreCalculator.average(scores));
    }
}
