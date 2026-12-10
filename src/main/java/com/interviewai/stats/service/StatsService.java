package com.interviewai.stats.service;

import com.interviewai.interview.dto.SkillScoreDTO;
import com.interviewai.interview.entity.InterviewSession;
import com.interviewai.interview.repository.InterviewAnswerRepository;
import com.interviewai.interview.repository.InterviewSessionRepository;
import com.interviewai.interview.util.SkillBreakdownCalculator.ScoredTopic;
import com.interviewai.stats.dto.StatsDTO;
import com.interviewai.stats.dto.TrendPointDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class StatsService {

    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    private final InterviewSessionRepository sessionRepository;
    private final InterviewAnswerRepository answerRepository;

    public StatsService(
            InterviewSessionRepository sessionRepository,
            InterviewAnswerRepository answerRepository) {
        this.sessionRepository = sessionRepository;
        this.answerRepository = answerRepository;
    }

    @Transactional(readOnly = true)
    public StatsDTO statsFor(Long userId) {

        List<InterviewSession> sessions = sessionRepository.findByUserIdOrderByStartedAtDesc(userId);

        if (sessions.isEmpty()) {
            return new StatsDTO(0, 0, 0, null, null, 0, List.of(), List.of(), List.of(),
                    StatsCalculator.badges(0, 0, 0, List.of(), List.of()));
        }

        List<Long> sessionIds = sessions.stream().map(InterviewSession::getId).toList();

        List<ScoredTopic> topicScores = new ArrayList<>();
        List<Integer> allScores = new ArrayList<>();
        Set<LocalDate> activeDays = new HashSet<>();

        for (Object[] row : answerRepository.topicScoreRows(sessionIds)) {
            Integer score = row[2] == null ? null : ((Number) row[2]).intValue();
            topicScores.add(new ScoredTopic((String) row[1], score));

            if (score != null) {
                allScores.add(score);
            }
            if (row[3] instanceof LocalDateTime answeredAt) {
                activeDays.add(answeredAt.toLocalDate());
            }
        }

        Map<Long, Double> sessionAverages = new HashMap<>();
        for (Object[] row : answerRepository.averageScoresBySession(sessionIds)) {
            sessionAverages.put((Long) row[0], StatsCalculator.round1(((Number) row[1]).doubleValue()));
        }

        // Oldest first so the chart reads left to right.
        List<TrendPointDTO> trend = new ArrayList<>();
        List<Double> chronological = new ArrayList<>();
        int completed = 0;

        for (int i = sessions.size() - 1; i >= 0; i--) {
            InterviewSession session = sessions.get(i);

            if (!Boolean.TRUE.equals(session.getCompleted())) {
                continue;
            }

            completed++;
            Double average = sessionAverages.get(session.getId());

            if (average != null && session.getStartedAt() != null) {
                trend.add(new TrendPointDTO(session.getId(), session.getStartedAt(),
                        session.getStartedAt().format(LABEL), average));
                chronological.add(average);
            }
        }

        double best = chronological.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        int streak = StatsCalculator.streakDays(activeDays, LocalDate.now());

        List<SkillScoreDTO> allTopics = com.interviewai.interview.util.SkillBreakdownCalculator.compute(topicScores);

        return new StatsDTO(
                sessions.size(),
                completed,
                allScores.size(),
                StatsCalculator.averageOrNull(allScores),
                chronological.isEmpty() ? null : best,
                streak,
                trend,
                StatsCalculator.strongest(topicScores, 5, 1),
                StatsCalculator.weakest(topicScores, 5, 1),
                StatsCalculator.badges(completed, streak, best, chronological, allTopics));
    }
}
