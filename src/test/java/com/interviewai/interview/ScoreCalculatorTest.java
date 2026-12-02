package com.interviewai.interview;

import com.interviewai.interview.util.ScoreCalculator;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ScoreCalculatorTest {

    @Test
    void clampKeepsScoresInRange() {
        assertThat(ScoreCalculator.clamp(null)).isZero();
        assertThat(ScoreCalculator.clamp(-3)).isZero();
        assertThat(ScoreCalculator.clamp(7)).isEqualTo(7);
        assertThat(ScoreCalculator.clamp(42)).isEqualTo(10);
    }

    @Test
    void overallUsesWeights() {
        // 7*0.5 + 6*0.3 + 5*0.2 = 6.3 -> 6
        assertThat(ScoreCalculator.overall(7, 6, 5)).isEqualTo(6);
        // 10*0.5 + 10*0.3 + 10*0.2 = 10
        assertThat(ScoreCalculator.overall(10, 10, 10)).isEqualTo(10);
        // 0 everywhere
        assertThat(ScoreCalculator.overall(0, 0, 0)).isZero();
    }

    @Test
    void overallTreatsMissingScoresAsZeroAndClampsExtremes() {
        assertThat(ScoreCalculator.overall(null, null, null)).isZero();
        assertThat(ScoreCalculator.overall(99, 99, 99)).isEqualTo(10);
    }

    @Test
    void averageRoundsToOneDecimal() {
        assertThat(ScoreCalculator.average(List.of(7, 8, 8))).isEqualTo(7.7);
        assertThat(ScoreCalculator.average(List.of(5))).isEqualTo(5.0);
    }

    @Test
    void averageOfNothingIsZero() {
        assertThat(ScoreCalculator.average(List.of())).isZero();
        assertThat(ScoreCalculator.average(null)).isZero();
        assertThat(ScoreCalculator.average(Arrays.asList((Integer) null))).isZero();
    }

    @Test
    void levelBands() {
        assertThat(ScoreCalculator.level(9.1)).isEqualTo("Excellent");
        assertThat(ScoreCalculator.level(8.0)).isEqualTo("Excellent");
        assertThat(ScoreCalculator.level(6.5)).isEqualTo("Good");
        assertThat(ScoreCalculator.level(4.0)).isEqualTo("Fair");
        assertThat(ScoreCalculator.level(2.0)).isEqualTo("Needs improvement");
    }
}
