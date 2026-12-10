package com.interviewai.interview.service;

import com.interviewai.ai.dto.GeneratedQuestionDTO;
import com.interviewai.ai.service.ResumeAiService;
import com.interviewai.common.error.AiServiceException;
import com.interviewai.common.error.BadRequestException;
import com.interviewai.common.error.ResourceNotFoundException;
import com.interviewai.interview.dto.*;
import com.interviewai.interview.entity.*;
import com.interviewai.interview.model.Difficulty;
import com.interviewai.interview.model.InterviewConfig;
import com.interviewai.interview.model.InterviewType;
import com.interviewai.interview.model.TranscriptEntry;
import com.interviewai.interview.repository.*;
import com.interviewai.interview.util.ScoreCalculator;
import com.interviewai.interview.util.SkillBreakdownCalculator;
import com.interviewai.interview.util.SkillBreakdownCalculator.ScoredTopic;
import com.interviewai.resume.entity.Resume;
import com.interviewai.resume.repository.ResumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InterviewServiceImpl implements InterviewService {

    private static final String DEFAULT_TOPIC = "General";
    private static final int MAX_TOPIC_LENGTH = 60;

    private final ResumeAiService resumeAiService;
    private final ResumeRepository resumeRepository;
    private final InterviewSessionRepository sessionRepository;
    private final InterviewQuestionRepository questionRepository;
    private final InterviewAnswerRepository answerRepository;
    private final InterviewFollowupRepository followupRepository;
    private final InterviewReportRepository reportRepository;
    private final TransactionTemplate transactionTemplate;

    public InterviewServiceImpl(
            ResumeAiService resumeAiService,
            ResumeRepository resumeRepository,
            InterviewSessionRepository sessionRepository,
            InterviewQuestionRepository questionRepository,
            InterviewAnswerRepository answerRepository,
            InterviewFollowupRepository followupRepository,
            InterviewReportRepository reportRepository,
            TransactionTemplate transactionTemplate) {

        this.resumeAiService = resumeAiService;
        this.resumeRepository = resumeRepository;
        this.sessionRepository = sessionRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.followupRepository = followupRepository;
        this.reportRepository = reportRepository;
        this.transactionTemplate = transactionTemplate;
    }

    // ------------------------------------------------------------------
    // Starting and running an interview
    // ------------------------------------------------------------------

    @Override
    public SessionResponseDTO startInterview(Long userId, Long resumeId, StartInterviewRequest request) {

        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        InterviewConfig config = InterviewConfig.from(request);

        // The slow model call happens before any database transaction is opened.
        List<GeneratedQuestionDTO> questions = cleanQuestions(
                resumeAiService.generateQuestions(resume.getResumeText(), config),
                config.questionCount());

        if (questions.isEmpty()) {
            throw new AiServiceException(
                    "The AI service did not return any interview questions. Please try again.", null);
        }

        return transactionTemplate.execute(status -> {

            InterviewSession session = sessionRepository.save(
                    InterviewSession.builder()
                            .userId(userId)
                            .resumeId(resumeId)
                            .targetRole(config.targetRole())
                            .experienceLevel(config.experienceLevel())
                            .interviewType(config.interviewType().name())
                            .difficulty(config.difficulty().name())
                            .jobDescription(config.jobDescription())
                            .totalQuestions(questions.size())
                            .currentQuestionIndex(0)
                            .completed(false)
                            .startedAt(LocalDateTime.now())
                            .build());

            List<InterviewQuestion> entities = new ArrayList<>();
            int order = 1;

            for (GeneratedQuestionDTO generated : questions) {
                entities.add(InterviewQuestion.builder()
                        .sessionId(session.getId())
                        .question(generated.question().trim())
                        .topic(cleanTopic(generated.topic()))
                        .difficulty(generated.difficulty() == null ? null : generated.difficulty().trim().toLowerCase())
                        .questionOrder(order++)
                        .build());
            }

            questionRepository.saveAll(entities);

            return toSessionResponse(session);
        });
    }

    @Override
    public QuestionResponseDTO getCurrentQuestion(Long userId, Long sessionId) {

        InterviewSession session = requireSession(userId, sessionId);
        requireActive(session);

        int index = currentIndex(session);

        InterviewQuestion question = currentQuestion(sessionId, index);

        return QuestionResponseDTO.builder()
                .questionNumber(index + 1)
                .totalQuestions(totalQuestions(session))
                .question(question.getQuestion())
                .topic(question.getTopic())
                .difficulty(question.getDifficulty())
                .build();
    }

    @Override
    public AnswerEvaluationDTO submitAnswer(Long userId, Long sessionId, AnswerRequestDTO request) {

        InterviewSession session = requireSession(userId, sessionId);
        requireActive(session);

        String answerText = request == null || request.getAnswer() == null
                ? ""
                : request.getAnswer().trim();

        if (answerText.isEmpty()) {
            throw new BadRequestException("Answer must not be empty");
        }

        int index = currentIndex(session);
        InterviewQuestion question = currentQuestion(sessionId, index);

        // Guards against a double click or a retried request saving the answer twice.
        if (answerRepository.existsBySessionIdAndQuestionId(sessionId, question.getId())) {
            throw new BadRequestException("This question has already been answered");
        }

        AnswerEvaluationDTO evaluation = resumeAiService.evaluateAnswer(
                question.getQuestion(),
                answerText,
                question.getTopic(),
                InterviewConfig.fromSession(session));

        boolean finished = index + 1 >= totalQuestions(session);

        Integer duration = request.getDurationSeconds();

        transactionTemplate.executeWithoutResult(status -> {

            answerRepository.save(InterviewAnswer.builder()
                    .sessionId(sessionId)
                    .questionId(question.getId())
                    .answer(answerText)
                    .score(evaluation.getScore())
                    .accuracyScore(evaluation.getAccuracyScore())
                    .depthScore(evaluation.getDepthScore())
                    .clarityScore(evaluation.getClarityScore())
                    .feedback(evaluation.getFeedback())
                    .improvements(joinLines(evaluation.getImprovements()))
                    .idealAnswer(evaluation.getIdealAnswer())
                    .durationSeconds(duration == null || duration < 0 ? null : duration)
                    .answeredAt(LocalDateTime.now())
                    .build());

            session.setCurrentQuestionIndex(index + 1);

            if (finished) {
                session.setCompleted(true);
                session.setCompletedAt(LocalDateTime.now());
            }

            sessionRepository.save(session);
        });

        evaluation.setQuestionCompleted(true);
        evaluation.setNextQuestionAvailable(!finished);
        evaluation.setCurrentQuestionIndex(index);

        return evaluation;
    }

    @Override
    public InterviewStatusDTO getStatus(Long userId, Long sessionId) {

        InterviewSession session = requireSession(userId, sessionId);

        int total = totalQuestions(session);
        int answered = Math.min(currentIndex(session), total);
        boolean completed = isCompleted(session);

        return InterviewStatusDTO.builder()
                .sessionId(sessionId)
                .answeredQuestions(answered)
                .totalQuestions(total)
                .currentQuestion(completed ? total : Math.min(answered + 1, total))
                .progress(total == 0 ? 0 : answered * 100 / total)
                .completed(completed)
                .build();
    }

    // ------------------------------------------------------------------
    // Follow-up questions
    // ------------------------------------------------------------------

    @Override
    public FollowupQuestionDTO generateFollowupQuestion(Long userId, Long sessionId) {

        InterviewSession session = requireSession(userId, sessionId);

        // The follow-up belongs to the question that was just answered, which
        // is the one at position "number of answered questions".
        int answered = currentIndex(session);

        if (answered < 1) {
            throw new BadRequestException("Answer a question before asking for a follow-up");
        }

        InterviewQuestion question = currentQuestion(sessionId, answered - 1);

        Optional<InterviewFollowup> existing =
                followupRepository.findFirstBySessionIdAndQuestionIdOrderByIdDesc(sessionId, question.getId());

        if (existing.isPresent()) {
            return new FollowupQuestionDTO(existing.get().getId(), existing.get().getFollowupQuestion());
        }

        InterviewAnswer answer = answerRepository
                .findBySessionIdAndQuestionId(sessionId, question.getId())
                .orElseThrow(() -> new BadRequestException("Answer the question before asking for a follow-up"));

        String followupText = resumeAiService.generateFollowupQuestion(question.getQuestion(), answer.getAnswer());

        InterviewFollowup saved = followupRepository.save(
                InterviewFollowup.builder()
                        .sessionId(sessionId)
                        .questionId(question.getId())
                        .followupQuestion(followupText)
                        .build());

        return new FollowupQuestionDTO(saved.getId(), saved.getFollowupQuestion());
    }

    @Override
    public AnswerEvaluationDTO evaluateFollowupAnswer(Long userId, Long followupId, String answer) {

        InterviewFollowup followup = followupRepository.findById(followupId)
                .orElseThrow(() -> new ResourceNotFoundException("Follow-up question not found"));

        InterviewSession session = requireSession(userId, followup.getSessionId());

        if (followup.getFollowupAnswer() != null) {
            throw new BadRequestException("This follow-up has already been answered");
        }

        String answerText = answer == null ? "" : answer.trim();

        if (answerText.isEmpty()) {
            throw new BadRequestException("Answer must not be empty");
        }

        String topic = questionRepository.findById(followup.getQuestionId())
                .map(InterviewQuestion::getTopic)
                .orElse(DEFAULT_TOPIC);

        AnswerEvaluationDTO evaluation = resumeAiService.evaluateAnswer(
                followup.getFollowupQuestion(),
                answerText,
                topic,
                InterviewConfig.fromSession(session));

        followup.setFollowupAnswer(answerText);
        followup.setScore(evaluation.getScore());
        followup.setFeedback(evaluation.getFeedback());
        followupRepository.save(followup);

        evaluation.setQuestionCompleted(true);
        evaluation.setNextQuestionAvailable(!isCompleted(session));
        evaluation.setCurrentQuestionIndex(currentIndex(session));

        return evaluation;
    }

    // ------------------------------------------------------------------
    // Results
    // ------------------------------------------------------------------

    @Override
    public List<InterviewHistoryDTO> getHistory(Long userId, Long sessionId) {

        requireSession(userId, sessionId);

        List<InterviewAnswer> answers = answerRepository.findBySessionIdOrderByIdAsc(sessionId);
        Map<Long, InterviewQuestion> questions = questionsById(sessionId);
        Map<Long, InterviewFollowup> followups = followupsByQuestion(sessionId);

        List<InterviewHistoryDTO> history = new ArrayList<>();

        for (InterviewAnswer answer : answers) {

            InterviewQuestion question = questions.get(answer.getQuestionId());
            InterviewFollowup followup = followups.get(answer.getQuestionId());

            history.add(InterviewHistoryDTO.builder()
                    .questionNumber(question == null ? null : question.getQuestionOrder())
                    .question(question == null ? "" : question.getQuestion())
                    .topic(question == null ? DEFAULT_TOPIC : question.getTopic())
                    .answer(answer.getAnswer())
                    .score(answer.getScore())
                    .accuracyScore(answer.getAccuracyScore())
                    .depthScore(answer.getDepthScore())
                    .clarityScore(answer.getClarityScore())
                    .feedback(answer.getFeedback())
                    .improvements(splitLines(answer.getImprovements()))
                    .idealAnswer(answer.getIdealAnswer())
                    .durationSeconds(answer.getDurationSeconds())
                    .followupQuestion(followup == null ? null : followup.getFollowupQuestion())
                    .followupAnswer(followup == null ? null : followup.getFollowupAnswer())
                    .followupScore(followup == null ? null : followup.getScore())
                    .followupFeedback(followup == null ? null : followup.getFeedback())
                    .build());
        }

        return history;
    }

    @Override
    public InterviewDashboardDTO getDashboard(Long userId, Long sessionId) {

        InterviewSession session = requireSession(userId, sessionId);

        List<InterviewAnswer> answers = answerRepository.findBySessionIdOrderByIdAsc(sessionId);
        double average = ScoreCalculator.average(
                answers.stream().map(InterviewAnswer::getScore).toList());

        return InterviewDashboardDTO.builder()
                .answeredQuestions(answers.size())
                .totalQuestions(totalQuestions(session))
                .averageScore(average)
                .performanceLevel(ScoreCalculator.level(average))
                .completed(isCompleted(session))
                .targetRole(session.getTargetRole())
                .interviewType(session.getInterviewType())
                .difficulty(session.getDifficulty())
                .skillBreakdown(skillBreakdown(sessionId, answers))
                .build();
    }

    @Override
    public InterviewCompleteResponseDTO completeInterview(Long userId, Long sessionId) {

        InterviewSession session = requireSession(userId, sessionId);

        List<InterviewAnswer> answers = answerRepository.findBySessionIdOrderByIdAsc(sessionId);

        if (answers.isEmpty()) {
            throw new BadRequestException("Answer at least one question before finishing the interview");
        }

        // Allows finishing early, and is safe to call again once finished.
        if (!isCompleted(session)) {
            session.setCompleted(true);
            session.setCompletedAt(LocalDateTime.now());
            sessionRepository.save(session);
        }

        if (reportRepository.findBySessionId(sessionId).isEmpty()) {
            createReport(session, answers);
        }

        return new InterviewCompleteResponseDTO(sessionId, true, "Interview completed successfully");
    }

    @Override
    public FinalReportDTO getFinalReport(Long userId, Long sessionId) {
        return buildFinalReport(requireSession(userId, sessionId));
    }

    @Override
    public SessionResponseDTO retakeInterview(Long userId, Long sessionId) {

        InterviewSession original = requireSession(userId, sessionId);

        StartInterviewRequest request = new StartInterviewRequest(
                original.getTargetRole(),
                original.getExperienceLevel(),
                parseEnum(InterviewType.class, original.getInterviewType()),
                parseEnum(Difficulty.class, original.getDifficulty()),
                original.getTotalQuestions() == null ? null : Math.max(3, original.getTotalQuestions()),
                original.getJobDescription());

        return startInterview(userId, original.getResumeId(), request);
    }

    @Override
    public String shareReport(Long userId, Long sessionId) {

        InterviewSession session = requireSession(userId, sessionId);

        if (reportRepository.findBySessionId(sessionId).isEmpty()) {
            throw new BadRequestException("Finish the interview before sharing its report");
        }

        if (session.getShareToken() == null) {
            session.setShareToken(
                    UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", ""));
            sessionRepository.save(session);
        }

        return session.getShareToken();
    }

    @Override
    public void unshareReport(Long userId, Long sessionId) {

        InterviewSession session = requireSession(userId, sessionId);
        session.setShareToken(null);
        sessionRepository.save(session);
    }

    @Override
    public FinalReportDTO getSharedReport(String token) {

        InterviewSession session = sessionRepository.findByShareToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("This shared report does not exist or is no longer shared"));

        return buildFinalReport(session);
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value) {
        if (value == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private FinalReportDTO buildFinalReport(InterviewSession session) {

        Long sessionId = session.getId();

        InterviewReport report = reportRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("The final report is not ready yet"));

        List<InterviewAnswer> answers = answerRepository.findBySessionIdOrderByIdAsc(sessionId);

        double average = report.getAverageScore() == null ? 0 : report.getAverageScore();

        return new FinalReportDTO(
                sessionId,
                average,
                ScoreCalculator.level(average),
                report.getTechnicalLevel(),
                report.getCommunicationLevel(),
                report.getHiringRecommendation(),
                report.getOverallSummary(),
                splitLines(report.getStrengths()),
                splitLines(report.getWeaknesses()),
                splitLines(report.getRecommendations()),
                skillBreakdown(sessionId, answers),
                session.getTargetRole(),
                session.getInterviewType(),
                session.getDifficulty(),
                report.getCreatedAt());
    }

    // ------------------------------------------------------------------
    // Listing and deleting
    // ------------------------------------------------------------------

    @Override
    public List<InterviewSummaryDTO> listInterviews(Long userId) {

        List<InterviewSession> sessions = sessionRepository.findByUserIdOrderByStartedAtDesc(userId);

        if (sessions.isEmpty()) {
            return List.of();
        }

        List<Long> sessionIds = sessions.stream().map(InterviewSession::getId).toList();
        List<Long> resumeIds = sessions.stream().map(InterviewSession::getResumeId).distinct().toList();

        Map<Long, Double> averages = new HashMap<>();
        for (Object[] row : answerRepository.averageScoresBySession(sessionIds)) {
            averages.put((Long) row[0], Math.round(((Number) row[1]).doubleValue() * 10) / 10.0);
        }

        Map<Long, String> resumeNames = new HashMap<>();
        for (Resume resume : resumeRepository.findAllById(resumeIds)) {
            resumeNames.put(resume.getId(), resume.getFileName());
        }

        List<InterviewSummaryDTO> summaries = new ArrayList<>();

        for (InterviewSession session : sessions) {
            summaries.add(new InterviewSummaryDTO(
                    session.getId(),
                    session.getResumeId(),
                    resumeNames.get(session.getResumeId()),
                    session.getTargetRole(),
                    session.getInterviewType(),
                    session.getDifficulty(),
                    session.getStartedAt(),
                    isCompleted(session),
                    currentIndex(session),
                    totalQuestions(session),
                    averages.get(session.getId())));
        }

        return summaries;
    }

    @Override
    public void deleteInterview(Long userId, Long sessionId) {
        deleteSessionData(requireSession(userId, sessionId));
    }

    @Override
    public void deleteInterviewsForResume(Long userId, Long resumeId) {
        sessionRepository.findByResumeIdAndUserId(resumeId, userId).forEach(this::deleteSessionData);
    }

    @Override
    public void deleteAllInterviews(Long userId) {
        sessionRepository.findByUserIdOrderByStartedAtDesc(userId).forEach(this::deleteSessionData);
    }

    private void deleteSessionData(InterviewSession session) {

        Long sessionId = session.getId();

        transactionTemplate.executeWithoutResult(status -> {
            reportRepository.deleteBySessionId(sessionId);
            followupRepository.deleteBySessionId(sessionId);
            answerRepository.deleteBySessionId(sessionId);
            questionRepository.deleteBySessionId(sessionId);
            sessionRepository.delete(session);
        });
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private void createReport(InterviewSession session, List<InterviewAnswer> answers) {

        Long sessionId = session.getId();

        Map<Long, InterviewQuestion> questions = questionsById(sessionId);
        Map<Long, InterviewFollowup> followups = followupsByQuestion(sessionId);

        List<TranscriptEntry> transcript = new ArrayList<>();

        for (InterviewAnswer answer : answers) {

            InterviewQuestion question = questions.get(answer.getQuestionId());
            InterviewFollowup followup = followups.get(answer.getQuestionId());
            boolean followupAnswered = followup != null && followup.getFollowupAnswer() != null;

            transcript.add(new TranscriptEntry(
                    question == null ? "" : question.getQuestion(),
                    question == null ? DEFAULT_TOPIC : question.getTopic(),
                    answer.getAnswer(),
                    answer.getScore() == null ? 0 : answer.getScore(),
                    followupAnswered ? followup.getFollowupQuestion() : null,
                    followupAnswered ? followup.getFollowupAnswer() : null,
                    followupAnswered ? followup.getScore() : null));
        }

        // The average comes from the stored scores, never from the model.
        double average = ScoreCalculator.average(
                answers.stream().map(InterviewAnswer::getScore).toList());

        InterviewReportDTO generated = resumeAiService.generateInterviewReport(
                transcript, InterviewConfig.fromSession(session), average);

        reportRepository.save(InterviewReport.builder()
                .sessionId(sessionId)
                .averageScore(average)
                .strengths(joinLines(generated.getStrengths()))
                .weaknesses(joinLines(generated.getWeaknesses()))
                .recommendations(joinLines(generated.getRecommendations()))
                .overallSummary(generated.getOverallSummary())
                .hiringRecommendation(generated.getHiringRecommendation())
                .communicationLevel(generated.getCommunicationLevel())
                .technicalLevel(generated.getTechnicalLevel())
                .createdAt(LocalDateTime.now())
                .build());
    }

    private List<com.interviewai.interview.dto.SkillScoreDTO> skillBreakdown(
            Long sessionId, List<InterviewAnswer> answers) {

        Map<Long, InterviewQuestion> questions = questionsById(sessionId);

        List<ScoredTopic> scored = answers.stream()
                .map(answer -> {
                    InterviewQuestion question = questions.get(answer.getQuestionId());
                    return new ScoredTopic(question == null ? null : question.getTopic(), answer.getScore());
                })
                .toList();

        return SkillBreakdownCalculator.compute(scored);
    }

    private Map<Long, InterviewQuestion> questionsById(Long sessionId) {
        return questionRepository.findBySessionIdOrderByQuestionOrder(sessionId).stream()
                .collect(Collectors.toMap(InterviewQuestion::getId, Function.identity()));
    }

    private Map<Long, InterviewFollowup> followupsByQuestion(Long sessionId) {
        Map<Long, InterviewFollowup> byQuestion = new HashMap<>();

        // Ordered by id so the latest follow-up for a question wins.
        followupRepository.findBySessionId(sessionId).stream()
                .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                .forEach(followup -> byQuestion.put(followup.getQuestionId(), followup));

        return byQuestion;
    }

    private InterviewSession requireSession(Long userId, Long sessionId) {
        return sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found"));
    }

    private void requireActive(InterviewSession session) {
        if (isCompleted(session)) {
            throw new BadRequestException("This interview is already completed");
        }
    }

    private InterviewQuestion currentQuestion(Long sessionId, int zeroBasedIndex) {
        return questionRepository.findBySessionIdAndQuestionOrder(sessionId, zeroBasedIndex + 1)
                .orElseThrow(() -> new BadRequestException("There are no more questions in this interview"));
    }

    private int totalQuestions(InterviewSession session) {
        if (session.getTotalQuestions() != null) {
            return session.getTotalQuestions();
        }
        return (int) questionRepository.countBySessionId(session.getId());
    }

    private static int currentIndex(InterviewSession session) {
        return session.getCurrentQuestionIndex() == null ? 0 : session.getCurrentQuestionIndex();
    }

    private static boolean isCompleted(InterviewSession session) {
        return Boolean.TRUE.equals(session.getCompleted());
    }

    private static SessionResponseDTO toSessionResponse(InterviewSession session) {
        return new SessionResponseDTO(
                session.getId(),
                session.getId(),
                session.getResumeId(),
                session.getTargetRole(),
                session.getExperienceLevel(),
                session.getInterviewType(),
                session.getDifficulty(),
                session.getTotalQuestions(),
                session.getStartedAt(),
                session.getCompleted());
    }

    /** Removes empty entries and trims the list to the requested size. */
    private static List<GeneratedQuestionDTO> cleanQuestions(List<GeneratedQuestionDTO> questions, int max) {
        if (questions == null) {
            return List.of();
        }

        return questions.stream()
                .filter(q -> q != null && q.question() != null && !q.question().isBlank())
                .limit(max)
                .toList();
    }

    private static String cleanTopic(String topic) {
        if (topic == null || topic.isBlank()) {
            return DEFAULT_TOPIC;
        }
        String trimmed = topic.trim();
        return trimmed.length() > MAX_TOPIC_LENGTH ? trimmed.substring(0, MAX_TOPIC_LENGTH) : trimmed;
    }

    static String joinLines(List<String> items) {
        if (items == null) {
            return "";
        }
        return items.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(item -> item.replace("\n", " ").trim())
                .collect(Collectors.joining("\n"));
    }

    static List<String> splitLines(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split("\\r?\\n"))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();
    }
}
