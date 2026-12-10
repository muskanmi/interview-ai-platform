package com.interviewai.interview.service;

import com.interviewai.interview.dto.*;

import java.util.List;

/**
 * Every operation takes the id of the signed-in user and only ever sees that
 * user's own interviews; anything else behaves as "not found".
 */
public interface InterviewService {

    SessionResponseDTO startInterview(Long userId, Long resumeId, StartInterviewRequest request);

    QuestionResponseDTO getCurrentQuestion(Long userId, Long sessionId);

    AnswerEvaluationDTO submitAnswer(Long userId, Long sessionId, AnswerRequestDTO request);

    InterviewStatusDTO getStatus(Long userId, Long sessionId);

    List<InterviewHistoryDTO> getHistory(Long userId, Long sessionId);

    InterviewDashboardDTO getDashboard(Long userId, Long sessionId);

    FollowupQuestionDTO generateFollowupQuestion(Long userId, Long sessionId);

    AnswerEvaluationDTO evaluateFollowupAnswer(Long userId, Long followupId, String answer);

    InterviewCompleteResponseDTO completeInterview(Long userId, Long sessionId);

    FinalReportDTO getFinalReport(Long userId, Long sessionId);

    List<InterviewSummaryDTO> listInterviews(Long userId);

    void deleteInterview(Long userId, Long sessionId);

    /** Removes every interview built on one resume (used when the resume is deleted). */
    void deleteInterviewsForResume(Long userId, Long resumeId);

    /** Removes all of a user's interviews (used when the account is deleted). */
    void deleteAllInterviews(Long userId);

    /** Starts a new interview with the same settings (and resume) as an earlier one. */
    SessionResponseDTO retakeInterview(Long userId, Long sessionId);

    /** Creates (or returns) the secret token of the public read-only report link. */
    String shareReport(Long userId, Long sessionId);

    void unshareReport(Long userId, Long sessionId);

    /** The report behind a public link; unknown tokens give "not found". */
    FinalReportDTO getSharedReport(String token);
}
