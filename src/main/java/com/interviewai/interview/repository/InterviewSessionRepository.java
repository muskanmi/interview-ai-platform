package com.interviewai.interview.repository;

import com.interviewai.interview.entity.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

    Optional<InterviewSession> findByIdAndUserId(Long id, Long userId);

    List<InterviewSession> findByUserIdOrderByStartedAtDesc(Long userId);

    List<InterviewSession> findByResumeIdAndUserId(Long resumeId, Long userId);

    Optional<InterviewSession> findByShareToken(String shareToken);
}
