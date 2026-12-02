package com.interviewai.interview.util;

import java.util.Collection;

/**
 * Scoring maths kept out of the LLM: the model rates individual criteria and
 * the application computes totals, so numbers are consistent and explainable.
 * All scores use a 0 to 10 scale.
 */
public final class ScoreCalculator {

    public static final int MAX_SCORE = 10;

    private static final double ACCURACY_WEIGHT = 0.5;
    private static final double DEPTH_WEIGHT = 0.3;
    private static final double CLARITY_WEIGHT = 0.2;

    private ScoreCalculator() {
    }

    /** Clamps a possibly missing or out-of-range score into 0..10. */
    public static int clamp(Integer score) {
        if (score == null) {
            return 0;
        }
        return Math.max(0, Math.min(MAX_SCORE, score));
    }

    /** Weighted overall score: accuracy 50%, depth 30%, clarity 20%. */
    public static int overall(Integer accuracy, Integer depth, Integer clarity) {
        double weighted = clamp(accuracy) * ACCURACY_WEIGHT
                + clamp(depth) * DEPTH_WEIGHT
                + clamp(clarity) * CLARITY_WEIGHT;
        return (int) Math.round(weighted);
    }

    /** Average rounded to one decimal place; 0 for an empty collection. */
    public static double average(Collection<Integer> scores) {
        if (scores == null || scores.isEmpty()) {
            return 0;
        }

        double sum = 0;
        int count = 0;

        for (Integer score : scores) {
            if (score != null) {
                sum += score;
                count++;
            }
        }

        if (count == 0) {
            return 0;
        }

        return Math.round(sum / count * 10) / 10.0;
    }

    /** Human readable band for an average score. */
    public static String level(double average) {
        if (average >= 8) {
            return "Excellent";
        }
        if (average >= 6) {
            return "Good";
        }
        if (average >= 4) {
            return "Fair";
        }
        return "Needs improvement";
    }
}
