package com.interviewai.interview.service;

import com.interviewai.interview.dto.*;

import java.util.List;

public interface InterviewService {

    SessionResponseDTO startInterview(Long resumeId, StartInterviewRequest request);

    QuestionResponseDTO getCurrentQuestion(Long sessionId);

    AnswerEvaluationDTO submitAnswer(Long sessionId, AnswerRequestDTO request);

    InterviewStatusDTO getStatus(Long sessionId);

    List<InterviewHistoryDTO> getHistory(Long sessionId);

    InterviewDashboardDTO getDashboard(Long sessionId);

    FollowupQuestionDTO generateFollowupQuestion(Long sessionId);

    AnswerEvaluationDTO evaluateFollowupAnswer(Long followupId, String answer);

    InterviewCompleteResponseDTO completeInterview(Long sessionId);

    FinalReportDTO getFinalReport(Long sessionId);
}
