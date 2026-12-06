package com.interviewai.interview.repository;

import com.interviewai.interview.entity.InterviewFollowup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewFollowupRepository
        extends JpaRepository<InterviewFollowup, Long> {

    List<InterviewFollowup> findBySessionId(Long sessionId);

    void deleteBySessionId(Long sessionId);

    Optional<InterviewFollowup> findFirstBySessionIdAndQuestionIdOrderByIdDesc(
            Long sessionId,
            Long questionId
    );
}
