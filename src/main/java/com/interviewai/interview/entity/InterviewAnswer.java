package com.interviewai.interview.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview_answers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;

    private Long questionId;

    @Column(columnDefinition = "TEXT")
    private String answer;

    /** Overall score from 0 to 10, derived from the three rubric scores. */
    private Integer score;

    private Integer accuracyScore;

    private Integer depthScore;

    private Integer clarityScore;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    /** Improvement tips, one per line. */
    @Column(columnDefinition = "TEXT")
    private String improvements;

    @Column(columnDefinition = "TEXT")
    private String idealAnswer;

    private Integer durationSeconds;

    private LocalDateTime answeredAt;
}
