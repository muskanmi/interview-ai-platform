package com.interviewai.interview.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Owner of the interview; every read and write is scoped to this user. */
    private Long userId;

    private Long resumeId;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private Integer currentQuestionIndex;

    private Integer totalQuestions;

    private Boolean completed;

    /** Random token of the public read-only report link; null while the report is private. */
    @Column(unique = true, length = 64)
    private String shareToken;

    private String targetRole;

    private String experienceLevel;

    private String interviewType;

    private String difficulty;

    @Column(columnDefinition = "TEXT")
    private String jobDescription;
}
