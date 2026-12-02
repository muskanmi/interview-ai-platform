package com.interviewai.interview.model;

/** How demanding the generated questions and the scoring should be. */
public enum Difficulty {

    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    private final String label;

    Difficulty(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Parses a stored value, falling back for missing or unknown input. */
    public static Difficulty fromString(String value, Difficulty fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Difficulty.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
