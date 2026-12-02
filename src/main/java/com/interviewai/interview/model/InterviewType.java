package com.interviewai.interview.model;

/** The style of interview a candidate wants to practise. */
public enum InterviewType {

    TECHNICAL("Technical"),
    BEHAVIORAL("Behavioral (HR)"),
    SYSTEM_DESIGN("System design"),
    MIXED("Mixed");

    private final String label;

    InterviewType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Parses a stored value, falling back for missing or unknown input. */
    public static InterviewType fromString(String value, InterviewType fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return InterviewType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
