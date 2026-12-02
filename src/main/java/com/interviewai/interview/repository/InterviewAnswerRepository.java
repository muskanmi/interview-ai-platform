package com.interviewai.interview.repository;

import com.interviewai.interview.entity.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewAnswerRepository
        extends JpaRepository<InterviewAnswer, Long> {

    List<InterviewAnswer> findBySessionIdOrderByIdAsc(Long sessionId);

    Optional<InterviewAnswer> findBySessionIdAndQuestionId(Long sessionId, Long questionId);

    boolean existsBySessionIdAndQuestionId(Long sessionId, Long questionId);
}
