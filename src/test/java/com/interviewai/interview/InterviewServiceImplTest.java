package com.interviewai.interview;

import com.interviewai.ai.dto.GeneratedQuestionDTO;
import com.interviewai.ai.service.ResumeAiService;
import com.interviewai.common.error.AiServiceException;
import com.interviewai.common.error.BadRequestException;
import com.interviewai.common.error.ResourceNotFoundException;
import com.interviewai.interview.dto.AnswerEvaluationDTO;
import com.interviewai.interview.dto.AnswerRequestDTO;
import com.interviewai.interview.dto.FinalReportDTO;
import com.interviewai.interview.dto.FollowupQuestionDTO;
import com.interviewai.interview.dto.InterviewReportDTO;
import com.interviewai.interview.dto.InterviewStatusDTO;
import com.interviewai.interview.dto.SessionResponseDTO;
import com.interviewai.interview.dto.StartInterviewRequest;
import com.interviewai.interview.entity.InterviewAnswer;
import com.interviewai.interview.entity.InterviewFollowup;
import com.interviewai.interview.entity.InterviewQuestion;
import com.interviewai.interview.entity.InterviewReport;
import com.interviewai.interview.entity.InterviewSession;
import com.interviewai.interview.model.Difficulty;
import com.interviewai.interview.model.InterviewConfig;
import com.interviewai.interview.model.InterviewType;
import com.interviewai.interview.repository.InterviewAnswerRepository;
import com.interviewai.interview.repository.InterviewFollowupRepository;
import com.interviewai.interview.repository.InterviewQuestionRepository;
import com.interviewai.interview.repository.InterviewReportRepository;
import com.interviewai.interview.repository.InterviewSessionRepository;
import com.interviewai.interview.service.InterviewServiceImpl;
import com.interviewai.resume.entity.Resume;
import com.interviewai.resume.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceImplTest {

    private static final Long USER_ID = 42L;

    @Mock private ResumeAiService ai;
    @Mock private ResumeRepository resumes;
    @Mock private InterviewSessionRepository sessions;
    @Mock private InterviewQuestionRepository questions;
    @Mock private InterviewAnswerRepository answers;
    @Mock private InterviewFollowupRepository followups;
    @Mock private InterviewReportRepository reports;
    @Mock private PlatformTransactionManager transactionManager;

    @Captor private ArgumentCaptor<List<InterviewQuestion>> questionsCaptor;
    @Captor private ArgumentCaptor<InterviewAnswer> answerCaptor;
    @Captor private ArgumentCaptor<InterviewReport> reportCaptor;

    private InterviewServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new InterviewServiceImpl(
                ai, resumes, sessions, questions, answers, followups, reports,
                new TransactionTemplate(transactionManager));
    }

    // ---------------------------------------------------------------- helpers

    private static InterviewSession session(long id, int index, int total, boolean completed) {
        return InterviewSession.builder()
                .id(id)
                .currentQuestionIndex(index)
                .totalQuestions(total)
                .completed(completed)
                .build();
    }

    private static InterviewQuestion question(long id, long sessionId, int order, String text, String topic) {
        return InterviewQuestion.builder()
                .id(id)
                .sessionId(sessionId)
                .questionOrder(order)
                .question(text)
                .topic(topic)
                .build();
    }

    private static AnswerRequestDTO answerRequest(String text) {
        AnswerRequestDTO request = new AnswerRequestDTO();
        request.setAnswer(text);
        return request;
    }

    private static AnswerEvaluationDTO evaluation(int score) {
        AnswerEvaluationDTO evaluation = new AnswerEvaluationDTO();
        evaluation.setScore(score);
        evaluation.setAccuracyScore(score);
        evaluation.setDepthScore(score);
        evaluation.setClarityScore(score);
        evaluation.setFeedback("Good");
        evaluation.setImprovements(List.of("Add an example", "Mention trade-offs"));
        evaluation.setIdealAnswer("Model answer");
        return evaluation;
    }

    // ------------------------------------------------------------------ start

    @Test
    void startInterviewStoresConfigAndOnlyValidQuestions() {
        Resume resume = Resume.builder().id(1L).resumeText("Java developer").build();
        when(resumes.findByIdAndUserId(1L, USER_ID)).thenReturn(Optional.of(resume));
        when(ai.generateQuestions(eq("Java developer"), any(InterviewConfig.class))).thenReturn(List.of(
                new GeneratedQuestionDTO("What is a bean?", "Spring", "EASY"),
                new GeneratedQuestionDTO("   ", "Ignored", "easy"),
                new GeneratedQuestionDTO("Explain CAP.", null, "hard")));
        when(sessions.save(any(InterviewSession.class))).thenAnswer(invocation -> {
            InterviewSession saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        SessionResponseDTO response = service.startInterview(USER_ID, 1L, new StartInterviewRequest(
                "Backend Engineer", "Mid", InterviewType.TECHNICAL, Difficulty.HARD, 5, null));

        assertThat(response.sessionId()).isEqualTo(10L);
        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.totalQuestions()).isEqualTo(2);
        assertThat(response.interviewType()).isEqualTo("TECHNICAL");
        assertThat(response.difficulty()).isEqualTo("HARD");
        assertThat(response.targetRole()).isEqualTo("Backend Engineer");

        verify(questions).saveAll(questionsCaptor.capture());
        List<InterviewQuestion> saved = questionsCaptor.getValue();
        assertThat(saved).hasSize(2);
        assertThat(saved.get(0).getTopic()).isEqualTo("Spring");
        assertThat(saved.get(0).getDifficulty()).isEqualTo("easy");
        assertThat(saved.get(0).getQuestionOrder()).isEqualTo(1);
        assertThat(saved.get(1).getTopic()).isEqualTo("General");
        assertThat(saved.get(1).getQuestionOrder()).isEqualTo(2);
        assertThat(saved.get(1).getSessionId()).isEqualTo(10L);
    }

    @Test
    void startInterviewWithoutBodyUsesDefaults() {
        Resume resume = Resume.builder().id(1L).resumeText("text").build();
        when(resumes.findByIdAndUserId(1L, USER_ID)).thenReturn(Optional.of(resume));
        when(ai.generateQuestions(eq("text"), any(InterviewConfig.class)))
                .thenReturn(List.of(new GeneratedQuestionDTO("Q?", "T", "easy")));
        when(sessions.save(any(InterviewSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SessionResponseDTO response = service.startInterview(USER_ID, 1L, null);

        assertThat(response.interviewType()).isEqualTo("MIXED");
        assertThat(response.difficulty()).isEqualTo("MEDIUM");
    }

    @Test
    void startInterviewFailsWhenNoQuestionsAreReturned() {
        Resume resume = Resume.builder().id(1L).resumeText("text").build();
        when(resumes.findByIdAndUserId(1L, USER_ID)).thenReturn(Optional.of(resume));
        when(ai.generateQuestions(eq("text"), any(InterviewConfig.class))).thenReturn(List.of());

        assertThatThrownBy(() -> service.startInterview(USER_ID, 1L, null))
                .isInstanceOf(AiServiceException.class);

        verifyNoInteractions(sessions);
    }

    @Test
    void startInterviewFailsForUnknownResume() {
        when(resumes.findByIdAndUserId(99L, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.startInterview(USER_ID, 99L, null))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ----------------------------------------------------------------- answer

    @Test
    void answeringTheLastQuestionCompletesTheSession() {
        InterviewSession session = session(5L, 1, 2, false);
        InterviewQuestion question = question(22L, 5L, 2, "Q2?", "Spring");

        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session));
        when(questions.findBySessionIdAndQuestionOrder(5L, 2)).thenReturn(Optional.of(question));
        when(answers.existsBySessionIdAndQuestionId(5L, 22L)).thenReturn(false);
        when(ai.evaluateAnswer(eq("Q2?"), eq("my answer"), eq("Spring"), any(InterviewConfig.class)))
                .thenReturn(evaluation(8));

        AnswerRequestDTO request = answerRequest("  my answer  ");
        request.setDurationSeconds(42);

        AnswerEvaluationDTO result = service.submitAnswer(USER_ID, 5L, request);

        assertThat(session.getCompleted()).isTrue();
        assertThat(session.getCurrentQuestionIndex()).isEqualTo(2);
        assertThat(session.getCompletedAt()).isNotNull();
        assertThat(result.getNextQuestionAvailable()).isFalse();
        assertThat(result.getQuestionCompleted()).isTrue();

        verify(answers).save(answerCaptor.capture());
        InterviewAnswer saved = answerCaptor.getValue();
        assertThat(saved.getAnswer()).isEqualTo("my answer");
        assertThat(saved.getScore()).isEqualTo(8);
        assertThat(saved.getDurationSeconds()).isEqualTo(42);
        assertThat(saved.getImprovements()).isEqualTo("Add an example\nMention trade-offs");
        assertThat(saved.getIdealAnswer()).isEqualTo("Model answer");
    }

    @Test
    void answeringAMiddleQuestionKeepsTheSessionOpen() {
        InterviewSession session = session(5L, 0, 3, false);
        InterviewQuestion question = question(21L, 5L, 1, "Q1?", "Java");

        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session));
        when(questions.findBySessionIdAndQuestionOrder(5L, 1)).thenReturn(Optional.of(question));
        when(ai.evaluateAnswer(eq("Q1?"), eq("answer"), eq("Java"), any(InterviewConfig.class)))
                .thenReturn(evaluation(6));

        AnswerEvaluationDTO result = service.submitAnswer(USER_ID, 5L, answerRequest("answer"));

        assertThat(session.getCompleted()).isFalse();
        assertThat(session.getCurrentQuestionIndex()).isEqualTo(1);
        assertThat(result.getNextQuestionAvailable()).isTrue();
        assertThat(result.getCurrentQuestionIndex()).isZero();
    }

    @Test
    void answeringTheSameQuestionTwiceIsRejected() {
        InterviewSession session = session(5L, 0, 3, false);
        InterviewQuestion question = question(21L, 5L, 1, "Q1?", "Java");

        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session));
        when(questions.findBySessionIdAndQuestionOrder(5L, 1)).thenReturn(Optional.of(question));
        when(answers.existsBySessionIdAndQuestionId(5L, 21L)).thenReturn(true);

        assertThatThrownBy(() -> service.submitAnswer(USER_ID, 5L, answerRequest("answer")))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(ai);
    }

    @Test
    void answeringACompletedInterviewIsRejected() {
        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session(5L, 3, 3, true)));

        assertThatThrownBy(() -> service.submitAnswer(USER_ID, 5L, answerRequest("answer")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void blankAnswersAreRejected() {
        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session(5L, 0, 3, false)));

        assertThatThrownBy(() -> service.submitAnswer(USER_ID, 5L, answerRequest("   ")))
                .isInstanceOf(BadRequestException.class);
    }

    // --------------------------------------------------------------- follow-up

    @Test
    void followUpTargetsTheQuestionThatWasJustAnswered() {
        // One question answered: the follow-up must be about question 1, not question 2.
        InterviewSession session = session(5L, 1, 3, false);
        InterviewQuestion answered = question(21L, 5L, 1, "Q1?", "Java");
        InterviewAnswer answer = InterviewAnswer.builder().id(1L).questionId(21L).answer("a1").build();

        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session));
        when(questions.findBySessionIdAndQuestionOrder(5L, 1)).thenReturn(Optional.of(answered));
        when(answers.findBySessionIdAndQuestionId(5L, 21L)).thenReturn(Optional.of(answer));
        when(ai.generateFollowupQuestion("Q1?", "a1")).thenReturn("Why?");
        when(followups.save(any(InterviewFollowup.class))).thenAnswer(invocation -> {
            InterviewFollowup saved = invocation.getArgument(0);
            saved.setId(99L);
            return saved;
        });

        FollowupQuestionDTO result = service.generateFollowupQuestion(USER_ID, 5L);

        assertThat(result.getFollowupId()).isEqualTo(99L);
        assertThat(result.getQuestion()).isEqualTo("Why?");
        verify(questions, never()).findBySessionIdAndQuestionOrder(5L, 2);
    }

    @Test
    void followUpIsNotGeneratedTwiceForTheSameQuestion() {
        InterviewSession session = session(5L, 1, 3, false);
        InterviewQuestion answered = question(21L, 5L, 1, "Q1?", "Java");
        InterviewFollowup existing = InterviewFollowup.builder()
                .id(7L).followupQuestion("Already asked").build();

        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session));
        when(questions.findBySessionIdAndQuestionOrder(5L, 1)).thenReturn(Optional.of(answered));
        when(followups.findFirstBySessionIdAndQuestionIdOrderByIdDesc(5L, 21L))
                .thenReturn(Optional.of(existing));

        FollowupQuestionDTO result = service.generateFollowupQuestion(USER_ID, 5L);

        assertThat(result.getFollowupId()).isEqualTo(7L);
        assertThat(result.getQuestion()).isEqualTo("Already asked");
        verifyNoInteractions(ai);
    }

    @Test
    void followUpRequiresAnAnsweredQuestion() {
        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session(5L, 0, 3, false)));

        assertThatThrownBy(() -> service.generateFollowupQuestion(USER_ID, 5L))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void followUpAnswerCannotBeSubmittedTwice() {
        InterviewFollowup answered = InterviewFollowup.builder()
                .id(7L).sessionId(5L).followupAnswer("done").build();

        when(followups.findById(7L)).thenReturn(Optional.of(answered));
        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session(5L, 1, 3, false)));

        assertThatThrownBy(() -> service.evaluateFollowupAnswer(USER_ID, 7L, "again"))
                .isInstanceOf(BadRequestException.class);
    }

    // ------------------------------------------------------------------ status

    @Test
    void statusReportsProgress() {
        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session(5L, 2, 4, false)));

        InterviewStatusDTO status = service.getStatus(USER_ID, 5L);

        assertThat(status.getAnsweredQuestions()).isEqualTo(2);
        assertThat(status.getTotalQuestions()).isEqualTo(4);
        assertThat(status.getProgress()).isEqualTo(50);
        assertThat(status.getCurrentQuestion()).isEqualTo(3);
        assertThat(status.getCompleted()).isFalse();
    }

    // ---------------------------------------------------------------- complete

    @Test
    void completingBuildsTheReportWithAScoreComputedFromStoredAnswers() {
        InterviewSession session = session(5L, 2, 2, true);
        InterviewQuestion q1 = question(21L, 5L, 1, "Q1?", "Java");
        InterviewQuestion q2 = question(22L, 5L, 2, "Q2?", "Spring");
        List<InterviewAnswer> stored = List.of(
                InterviewAnswer.builder().id(1L).questionId(21L).answer("a1").score(6).build(),
                InterviewAnswer.builder().id(2L).questionId(22L).answer("a2").score(9).build());

        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session));
        when(answers.findBySessionIdOrderByIdAsc(5L)).thenReturn(stored);
        when(questions.findBySessionIdOrderByQuestionOrder(5L)).thenReturn(List.of(q1, q2));

        InterviewReportDTO generated = new InterviewReportDTO();
        generated.setAverageScore(3.0); // the model's own number must be ignored
        generated.setStrengths(List.of("Clear communication", "Good Spring knowledge"));
        generated.setWeaknesses(List.of("Needs more depth"));
        generated.setRecommendations(List.of("Practise system design"));
        generated.setOverallSummary("Solid interview.");
        generated.setHiringRecommendation("Hire");
        generated.setTechnicalLevel("Intermediate");
        generated.setCommunicationLevel("Good");

        when(ai.generateInterviewReport(anyList(), any(InterviewConfig.class), eq(7.5))).thenReturn(generated);

        var response = service.completeInterview(USER_ID, 5L);

        assertThat(response.getCompleted()).isTrue();

        verify(reports).save(reportCaptor.capture());
        InterviewReport saved = reportCaptor.getValue();
        assertThat(saved.getAverageScore()).isEqualTo(7.5);
        assertThat(saved.getStrengths()).isEqualTo("Clear communication\nGood Spring knowledge");
        assertThat(saved.getHiringRecommendation()).isEqualTo("Hire");
    }

    @Test
    void completingWithoutAnyAnswerIsRejected() {
        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session(5L, 0, 3, false)));

        assertThatThrownBy(() -> service.completeInterview(USER_ID, 5L))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(ai);
    }

    @Test
    void completingEarlyMarksTheSessionCompleted() {
        InterviewSession session = session(5L, 1, 5, false);
        InterviewQuestion q1 = question(21L, 5L, 1, "Q1?", "Java");

        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session));
        when(answers.findBySessionIdOrderByIdAsc(5L)).thenReturn(List.of(
                InterviewAnswer.builder().id(1L).questionId(21L).answer("a1").score(5).build()));
        when(questions.findBySessionIdOrderByQuestionOrder(5L)).thenReturn(List.of(q1));
        when(ai.generateInterviewReport(anyList(), any(InterviewConfig.class), eq(5.0)))
                .thenReturn(new InterviewReportDTO());

        service.completeInterview(USER_ID, 5L);

        assertThat(session.getCompleted()).isTrue();
        assertThat(session.getCompletedAt()).isNotNull();
    }

    // ------------------------------------------------------------ final report

    @Test
    void finalReportIsNotFoundBeforeTheInterviewIsCompleted() {
        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session(5L, 1, 3, false)));

        assertThatThrownBy(() -> service.getFinalReport(USER_ID, 5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void finalReportSplitsListsAndComputesTheSkillBreakdown() {
        InterviewSession session = session(5L, 2, 2, true);
        session.setTargetRole("Backend Engineer");
        session.setInterviewType("TECHNICAL");

        InterviewReport report = InterviewReport.builder()
                .sessionId(5L)
                .averageScore(7.0)
                .strengths("Strong Java\nClear answers")
                .weaknesses("Weak testing")
                .recommendations("Write more tests")
                .overallSummary("Good")
                .build();

        when(sessions.findByIdAndUserId(5L, USER_ID)).thenReturn(Optional.of(session));
        when(reports.findBySessionId(5L)).thenReturn(Optional.of(report));
        when(answers.findBySessionIdOrderByIdAsc(5L)).thenReturn(List.of(
                InterviewAnswer.builder().id(1L).questionId(21L).score(6).build(),
                InterviewAnswer.builder().id(2L).questionId(22L).score(8).build()));
        when(questions.findBySessionIdOrderByQuestionOrder(5L)).thenReturn(List.of(
                question(21L, 5L, 1, "Q1?", "Java"),
                question(22L, 5L, 2, "Q2?", "Java")));

        FinalReportDTO result = service.getFinalReport(USER_ID, 5L);

        assertThat(result.strengths()).containsExactly("Strong Java", "Clear answers");
        assertThat(result.weaknesses()).containsExactly("Weak testing");
        assertThat(result.performanceLevel()).isEqualTo("Good");
        assertThat(result.targetRole()).isEqualTo("Backend Engineer");
        assertThat(result.skillBreakdown()).hasSize(1);
        assertThat(result.skillBreakdown().get(0).skill()).isEqualTo("Java");
        assertThat(result.skillBreakdown().get(0).averageScore()).isEqualTo(7.0);
        assertThat(result.skillBreakdown().get(0).questionCount()).isEqualTo(2);
    }
}
