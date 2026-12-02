package com.interviewai.interview.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;

    private Double averageScore;

    /** Strengths, one per line. */
    @Column(columnDefinition = "TEXT")
    private String strengths;

    /** Weaknesses, one per line. */
    @Column(columnDefinition = "TEXT")
    private String weaknesses;

    /** Recommendations, one per line. */
    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Column(columnDefinition = "TEXT")
    private String overallSummary;

    @Column(columnDefinition = "TEXT")
    private String hiringRecommendation;

    private String communicationLevel;

    private String technicalLevel;

    private LocalDateTime createdAt;
}
