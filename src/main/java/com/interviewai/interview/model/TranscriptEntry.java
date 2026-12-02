package com.interviewai.interview.model;

/** One answered question (and its follow-up) used to build the final report. */
public record TranscriptEntry(
        String question,
        String topic,
        String answer,
        int score,
        String followupQuestion,
        String followupAnswer,
        Integer followupScore
) {
}
