package com.interviewai.ai.service;

import com.interviewai.ai.client.LlmGateway;
import com.interviewai.ai.dto.ExperienceDTO;
import com.interviewai.ai.dto.GeneratedFollowupDTO;
import com.interviewai.ai.dto.GeneratedQuestionDTO;
import com.interviewai.ai.dto.GeneratedQuestionsDTO;
import com.interviewai.ai.dto.JobMatchDTO;
import com.interviewai.ai.dto.ResumeAnalysisDTO;
import com.interviewai.ai.prompt.PromptTemplates;
import com.interviewai.common.error.AiServiceException;
import com.interviewai.interview.dto.AnswerEvaluationDTO;
import com.interviewai.interview.dto.InterviewReportDTO;
import com.interviewai.interview.model.InterviewConfig;
import com.interviewai.interview.model.TranscriptEntry;
import com.interviewai.interview.util.ScoreCalculator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResumeAiServiceImpl implements ResumeAiService {

    private static final int MAX_LIST_ITEMS = 6;
    private static final int MIN_MEANINGFUL_ANSWER_LENGTH = 5;

    private final LlmGateway llm;

    public ResumeAiServiceImpl(LlmGateway llm) {
        this.llm = llm;
    }

    @Override
    public Double calculateExperience(String resumeText) {
        ExperienceDTO reply = llm.generateJson(
                PromptTemplates.SYSTEM, PromptTemplates.experience(resumeText), ExperienceDTO.class);

        if (reply.years() == null) {
            return null;
        }

        return Math.max(0, Math.min(60, reply.years()));
    }

    @Override
    public ResumeAnalysisDTO analyzeResume(String resumeText) {
        ResumeAnalysisDTO analysis = llm.generateJson(
                PromptTemplates.SYSTEM, PromptTemplates.resumeAnalysis(resumeText), ResumeAnalysisDTO.class);

        analysis.setStrengths(cleanList(analysis.getStrengths()));
        analysis.setWeaknesses(cleanList(analysis.getWeaknesses()));
        analysis.setMissingSkills(cleanList(analysis.getMissingSkills()));
        analysis.setSuggestions(cleanList(analysis.getSuggestions()));

        return analysis;
    }

    @Override
    public JobMatchDTO analyzeJobMatch(String resumeText, String jobDescription) {
        JobMatchDTO reply = llm.generateJson(
                PromptTemplates.SYSTEM,
                PromptTemplates.jobMatch(resumeText, jobDescription),
                JobMatchDTO.class);

        int score = reply.matchScore() == null ? 0 : Math.max(0, Math.min(100, reply.matchScore()));

        return new JobMatchDTO(
                score,
                cleanList(reply.matchedKeywords()),
                cleanList(reply.missingKeywords()),
                reply.summary() == null ? "" : reply.summary().trim(),
                cleanList(reply.suggestions()));
    }

    @Override
    public List<GeneratedQuestionDTO> generateQuestions(String resumeText, InterviewConfig config) {
        GeneratedQuestionsDTO reply = llm.generateJson(
                PromptTemplates.SYSTEM,
                PromptTemplates.questions(resumeText, config),
                GeneratedQuestionsDTO.class);

        if (reply.questions() == null) {
            throw new AiServiceException(
                    "The AI service did not return any interview questions. Please try again.", null);
        }

        return reply.questions();
    }

    @Override
    public AnswerEvaluationDTO evaluateAnswer(
            String question, String answer, String topic, InterviewConfig config) {

        // No point paying for a model call when there is nothing to grade.
        if (answer == null || answer.trim().length() < MIN_MEANINGFUL_ANSWER_LENGTH) {
            AnswerEvaluationDTO empty = new AnswerEvaluationDTO();
            empty.setAccuracyScore(0);
            empty.setDepthScore(0);
            empty.setClarityScore(0);
            empty.setScore(0);
            empty.setFeedback("No meaningful answer was provided for this question.");
            empty.setImprovements(List.of("Take a moment to structure your thoughts and answer in full sentences."));
            empty.setIdealAnswer("");
            return empty;
        }

        AnswerEvaluationDTO evaluation = llm.generateJson(
                PromptTemplates.SYSTEM,
                PromptTemplates.evaluation(question, answer, topic, config),
                AnswerEvaluationDTO.class);

        evaluation.setAccuracyScore(ScoreCalculator.clamp(evaluation.getAccuracyScore()));
        evaluation.setDepthScore(ScoreCalculator.clamp(evaluation.getDepthScore()));
        evaluation.setClarityScore(ScoreCalculator.clamp(evaluation.getClarityScore()));
        evaluation.setScore(ScoreCalculator.overall(
                evaluation.getAccuracyScore(),
                evaluation.getDepthScore(),
                evaluation.getClarityScore()));
        evaluation.setFeedback(evaluation.getFeedback() == null ? "" : evaluation.getFeedback().trim());
        evaluation.setImprovements(cleanList(evaluation.getImprovements()));
        evaluation.setIdealAnswer(evaluation.getIdealAnswer() == null ? "" : evaluation.getIdealAnswer().trim());

        return evaluation;
    }

    @Override
    public String generateFollowupQuestion(String question, String answer) {
        GeneratedFollowupDTO reply = llm.generateJson(
                PromptTemplates.SYSTEM,
                PromptTemplates.followup(question, answer),
                GeneratedFollowupDTO.class);

        if (reply.question() == null || reply.question().isBlank()) {
            throw new AiServiceException("The AI service did not return a follow-up question.", null);
        }

        return reply.question().trim();
    }

    @Override
    public InterviewReportDTO generateInterviewReport(
            List<TranscriptEntry> transcript, InterviewConfig config, double averageScore) {

        InterviewReportDTO report = llm.generateJson(
                PromptTemplates.SYSTEM,
                PromptTemplates.report(transcript, config, averageScore),
                InterviewReportDTO.class);

        report.setStrengths(cleanList(report.getStrengths()));
        report.setWeaknesses(cleanList(report.getWeaknesses()));
        report.setRecommendations(cleanList(report.getRecommendations()));
        report.setOverallSummary(report.getOverallSummary() == null ? "" : report.getOverallSummary().trim());
        report.setAverageScore(averageScore);

        return report;
    }

    /** Drops blanks and duplicates and caps the list so one answer cannot flood the UI. */
    private static List<String> cleanList(List<String> items) {
        if (items == null) {
            return List.of();
        }

        return items.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(String::trim)
                .distinct()
                .limit(MAX_LIST_ITEMS)
                .toList();
    }
}
