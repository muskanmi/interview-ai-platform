package com.interviewai.interview.util;

import com.interviewai.interview.dto.SkillScoreDTO;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Groups answer scores by topic to show where a candidate is strong or weak. */
public final class SkillBreakdownCalculator {

    private static final String DEFAULT_TOPIC = "General";

    /** One answer's topic and score. */
    public record ScoredTopic(String topic, Integer score) {
    }

    private SkillBreakdownCalculator() {
    }

    /** Topics keep the order in which they first appear in the interview. */
    public static List<SkillScoreDTO> compute(List<ScoredTopic> entries) {
        Map<String, List<Integer>> byTopic = new LinkedHashMap<>();

        for (ScoredTopic entry : entries) {
            if (entry == null || entry.score() == null) {
                continue;
            }

            String topic = entry.topic() == null || entry.topic().isBlank()
                    ? DEFAULT_TOPIC
                    : entry.topic().trim();

            byTopic.computeIfAbsent(topic, key -> new ArrayList<>()).add(entry.score());
        }

        List<SkillScoreDTO> result = new ArrayList<>();

        byTopic.forEach((topic, scores) ->
                result.add(new SkillScoreDTO(topic, ScoreCalculator.average(scores), scores.size())));

        return result;
    }
}
