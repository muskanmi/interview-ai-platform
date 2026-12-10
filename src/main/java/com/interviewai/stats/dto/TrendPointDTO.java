package com.interviewai.stats.dto;

import java.time.LocalDateTime;

/** Average score of one completed interview, used for the progress chart. */
public record TrendPointDTO(Long sessionId, LocalDateTime date, String label, double score) {
}
