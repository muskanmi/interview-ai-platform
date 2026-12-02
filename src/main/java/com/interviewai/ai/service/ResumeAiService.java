package com.interviewai.ai.service;

import com.interviewai.ai.dto.GeneratedQuestionDTO;
import com.interviewai.ai.dto.JobMatchDTO;
import com.interviewai.ai.dto.ResumeAnalysisDTO;
import com.interviewai.interview.dto.AnswerEvaluationDTO;
import com.interviewai.interview.dto.InterviewReportDTO;
import com.interviewai.interview.model.InterviewConfig;
import com.interviewai.interview.model.TranscriptEntry;

import java.util.List;

/** Everything the application asks the language model to do. */
public interface ResumeAiService {

    Double calculateExperience(String resumeText);

    ResumeAnalysisDTO analyzeResume(String resumeText);

    JobMatchDTO analyzeJobMatch(String resumeText, String jobDescription);

    List<GeneratedQuestionDTO> generateQuestions(String resumeText, InterviewConfig config);

    AnswerEvaluationDTO evaluateAnswer(String question, String answer, String topic, InterviewConfig config);

    String generateFollowupQuestion(String question, String answer);

    InterviewReportDTO generateInterviewReport(
            List<TranscriptEntry> transcript,
            InterviewConfig config,
            double averageScore);
}
