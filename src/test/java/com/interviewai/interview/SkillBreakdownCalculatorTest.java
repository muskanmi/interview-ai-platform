package com.interviewai.interview;

import com.interviewai.interview.dto.SkillScoreDTO;
import com.interviewai.interview.util.SkillBreakdownCalculator;
import com.interviewai.interview.util.SkillBreakdownCalculator.ScoredTopic;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SkillBreakdownCalculatorTest {

    @Test
    void groupsByTopicAndKeepsFirstSeenOrder() {
        List<SkillScoreDTO> result = SkillBreakdownCalculator.compute(List.of(
                new ScoredTopic("Spring", 8),
                new ScoredTopic("SQL", 4),
                new ScoredTopic("Spring", 6)));

        assertThat(result).hasSize(2);
        assertThat(result.get(0).skill()).isEqualTo("Spring");
        assertThat(result.get(0).averageScore()).isEqualTo(7.0);
        assertThat(result.get(0).questionCount()).isEqualTo(2);
        assertThat(result.get(1).skill()).isEqualTo("SQL");
        assertThat(result.get(1).averageScore()).isEqualTo(4.0);
    }

    @Test
    void blankTopicsFallBackToGeneral() {
        List<SkillScoreDTO> result = SkillBreakdownCalculator.compute(List.of(
                new ScoredTopic(null, 5),
                new ScoredTopic("  ", 7)));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).skill()).isEqualTo("General");
        assertThat(result.get(0).averageScore()).isEqualTo(6.0);
    }

    @Test
    void entriesWithoutScoresAreSkipped() {
        List<SkillScoreDTO> result = SkillBreakdownCalculator.compute(
                Arrays.asList(new ScoredTopic("Java", null), null, new ScoredTopic("Java", 9)));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).averageScore()).isEqualTo(9.0);
        assertThat(result.get(0).questionCount()).isEqualTo(1);
    }

    @Test
    void emptyInputGivesAnEmptyList() {
        assertThat(SkillBreakdownCalculator.compute(List.of())).isEmpty();
    }
}
