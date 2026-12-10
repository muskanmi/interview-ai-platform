package com.interviewai.stats;

import com.interviewai.interview.dto.SkillScoreDTO;
import com.interviewai.interview.util.SkillBreakdownCalculator.ScoredTopic;
import com.interviewai.stats.dto.BadgeDTO;
import com.interviewai.stats.service.StatsCalculator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatsCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);

    @Test
    void streakCountsConsecutiveDaysEndingTodayOrYesterday() {
        assertEquals(3, StatsCalculator.streakDays(
                List.of(TODAY, TODAY.minusDays(1), TODAY.minusDays(2), TODAY.minusDays(5)), TODAY));
        assertEquals(2, StatsCalculator.streakDays(
                List.of(TODAY.minusDays(1), TODAY.minusDays(2)), TODAY));
    }

    @Test
    void streakIsBrokenByAGapAndZeroWhenInactive() {
        assertEquals(0, StatsCalculator.streakDays(List.of(TODAY.minusDays(3)), TODAY));
        assertEquals(0, StatsCalculator.streakDays(List.of(), TODAY));
    }

    @Test
    void weakestAndStrongestAreOrderedByAverage() {
        List<ScoredTopic> entries = List.of(
                new ScoredTopic("Java", 90), new ScoredTopic("Java", 80),
                new ScoredTopic("SQL", 40), new ScoredTopic("React", 70));

        List<SkillScoreDTO> weakest = StatsCalculator.weakest(entries, 2, 1);
        assertEquals("SQL", weakest.get(0).skill());
        assertEquals("React", weakest.get(1).skill());

        assertEquals("Java", StatsCalculator.strongest(entries, 1, 1).get(0).skill());
        assertTrue(StatsCalculator.weakest(entries, 5, 2).stream().allMatch(s -> s.questionCount() >= 2));
    }

    @Test
    void badgesReflectProgress() {
        List<BadgeDTO> none = StatsCalculator.badges(0, 0, 0, List.of(), List.of());
        assertTrue(none.stream().noneMatch(BadgeDTO::earned));

        List<BadgeDTO> some = StatsCalculator.badges(5, 3, 85, List.of(60.0, 70.0, 85.0),
                List.of(new SkillScoreDTO("Java", 90, 3)));

        assertTrue(earned(some, "first-steps"));
        assertTrue(earned(some, "regular"));
        assertFalse(earned(some, "veteran"));
        assertTrue(earned(some, "high-scorer"));
        assertTrue(earned(some, "streak-3"));
        assertFalse(earned(some, "streak-7"));
        assertTrue(earned(some, "topic-master"));
        assertTrue(earned(some, "improver"));
    }

    private static boolean earned(List<BadgeDTO> badges, String id) {
        return badges.stream().filter(b -> b.id().equals(id)).findFirst().orElseThrow().earned();
    }
}
