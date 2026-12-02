package com.interviewai.ai;

import com.interviewai.ai.client.LlmGateway;
import com.interviewai.ai.dto.JobMatchDTO;
import com.interviewai.ai.service.ResumeAiServiceImpl;
import com.interviewai.interview.dto.AnswerEvaluationDTO;
import com.interviewai.interview.model.InterviewConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeAiServiceImplTest {

    @Mock
    private LlmGateway llm;

    private ResumeAiServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ResumeAiServiceImpl(llm);
    }

    @Test
    void scoresAreClampedAndTheOverallScoreIsComputedLocally() {
        AnswerEvaluationDTO reply = new AnswerEvaluationDTO();
        reply.setAccuracyScore(14);   // out of range
        reply.setDepthScore(6);
        reply.setClarityScore(null);  // missing
        reply.setScore(1);            // the model's own total must be ignored
        reply.setFeedback("  Nice  ");
        reply.setImprovements(Arrays.asList("Tip", " ", "Tip", null, "Other"));

        when(llm.generateJson(anyString(), anyString(), eq(AnswerEvaluationDTO.class))).thenReturn(reply);

        AnswerEvaluationDTO result = service.evaluateAnswer(
                "What is DI?", "Dependency injection supplies dependencies from outside.", "Spring",
                InterviewConfig.from(null));

        assertThat(result.getAccuracyScore()).isEqualTo(10);
        assertThat(result.getDepthScore()).isEqualTo(6);
        assertThat(result.getClarityScore()).isZero();
        // 10*0.5 + 6*0.3 + 0*0.2 = 6.8 -> 7
        assertThat(result.getScore()).isEqualTo(7);
        assertThat(result.getFeedback()).isEqualTo("Nice");
        assertThat(result.getImprovements()).containsExactly("Tip", "Other");
    }

    @Test
    void tooShortAnswersScoreZeroWithoutCallingTheModel() {
        AnswerEvaluationDTO result = service.evaluateAnswer(
                "What is DI?", "idk", "Spring", InterviewConfig.from(null));

        assertThat(result.getScore()).isZero();
        assertThat(result.getFeedback()).isNotBlank();
        verifyNoInteractions(llm);
    }

    @Test
    void jobMatchScoreIsClampedAndListsAreNeverNull() {
        when(llm.generateJson(anyString(), anyString(), eq(JobMatchDTO.class)))
                .thenReturn(new JobMatchDTO(140, List.of("Java", "Spring"), null, " Good fit ", null));

        JobMatchDTO result = service.analyzeJobMatch("resume", "job description");

        assertThat(result.matchScore()).isEqualTo(100);
        assertThat(result.matchedKeywords()).containsExactly("Java", "Spring");
        assertThat(result.missingKeywords()).isEmpty();
        assertThat(result.suggestions()).isEmpty();
        assertThat(result.summary()).isEqualTo("Good fit");
    }
}
