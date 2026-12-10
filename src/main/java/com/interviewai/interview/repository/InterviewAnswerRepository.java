package com.interviewai.interview.repository;

import com.interviewai.interview.entity.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewAnswerRepository
        extends JpaRepository<InterviewAnswer, Long> {

    List<InterviewAnswer> findBySessionIdOrderByIdAsc(Long sessionId);

    Optional<InterviewAnswer> findBySessionIdAndQuestionId(Long sessionId, Long questionId);

    boolean existsBySessionIdAndQuestionId(Long sessionId, Long questionId);

    void deleteBySessionId(Long sessionId);

    /** One row per session: [sessionId, average overall score]. */
    @Query("select a.sessionId, avg(a.score) from InterviewAnswer a "
            + "where a.sessionId in :sessionIds group by a.sessionId")
    List<Object[]> averageScoresBySession(@Param("sessionIds") Collection<Long> sessionIds);

    /** One row per answer: [sessionId, topic, score, answeredAt]. */
    @Query("select a.sessionId, q.topic, a.score, a.answeredAt from InterviewAnswer a, InterviewQuestion q "
            + "where a.questionId = q.id and a.sessionId in :sessionIds")
    List<Object[]> topicScoreRows(@Param("sessionIds") Collection<Long> sessionIds);
}
