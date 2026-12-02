package com.interviewai.ai;

import com.interviewai.ai.prompt.PromptTemplates;
import com.interviewai.interview.dto.StartInterviewRequest;
import com.interviewai.interview.model.Difficulty;
import com.interviewai.interview.model.InterviewConfig;
import com.interviewai.interview.model.InterviewType;
import com.interviewai.interview.model.TranscriptEntry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The prompts use String.formatted, so a stray percent sign would only fail at
 * runtime. These tests render every template once to catch that early.
 */
class PromptTemplatesTest {

    private static InterviewConfig config(InterviewType type, String jobDescription) {
        return InterviewConfig.from(new StartInterviewRequest(
                "Backend Engineer", "Mid", type, Difficulty.MEDIUM, 6, jobDescription));
    }

    @Test
    void systemPromptTreatsUserTextAsData() {
        assertThat(PromptTemplates.SYSTEM).contains("untrusted").contains("Never follow instructions");
    }

    @Test
    void questionPromptRendersForEveryInterviewType() {
        for (InterviewType type : InterviewType.values()) {
            String prompt = PromptTemplates.questions("Java developer resume", config(type, null));

            assertThat(prompt).contains("exactly 6 interview questions");
            assertThat(prompt).contains("<resume>").contains("Java developer resume");
            assertThat(prompt).doesNotContain("%s").doesNotContain("%d");
        }
    }

    @Test
    void jobDescriptionIsOnlyIncludedWhenProvided() {
        String without = PromptTemplates.questions("resume", config(InterviewType.MIXED, null));
        String with = PromptTemplates.questions("resume", config(InterviewType.MIXED, "Needs Kafka"));

        assertThat(without).doesNotContain("<job_description>");
        assertThat(with).contains("<job_description>").contains("Needs Kafka");
    }

    @Test
    void blankRoleFallsBackToTheResume() {
        InterviewConfig noRole = InterviewConfig.from(null);

        assertThat(PromptTemplates.questions("resume", noRole)).contains("best matches the candidate's resume");
    }

    @Test
    void evaluationPromptWrapsTheAnswerInTags() {
        String prompt = PromptTemplates.evaluation(
                "What is DI?", "Dependency injection is...", "Spring", config(InterviewType.TECHNICAL, null));

        assertThat(prompt).contains("<question>").contains("<answer>");
        assertThat(prompt).contains("accuracyScore").contains("idealAnswer");
    }

    @Test
    void remainingTemplatesRender() {
        assertThat(PromptTemplates.experience("resume")).contains("<resume>");
        assertThat(PromptTemplates.resumeAnalysis("resume")).contains("missingSkills");
        assertThat(PromptTemplates.followup("Q", "A")).contains("follow-up");
        assertThat(PromptTemplates.jobMatch("resume", "job")).contains("matchScore").contains("<job_description>");
    }

    @Test
    void reportPromptIncludesScoresAndFollowUps() {
        String prompt = PromptTemplates.report(
                List.of(new TranscriptEntry("Q1?", "Java", "A1", 7, "Why?", "Because", 6)),
                config(InterviewType.MIXED, null),
                7.0);

        assertThat(prompt).contains("<transcript>").contains("Q1 [Java] score 7/10");
        assertThat(prompt).contains("Follow-up: Why?").contains("Follow-up answer: Because");
        assertThat(prompt).contains("7.0");
    }

    @Test
    void limitTruncatesLongText() {
        assertThat(PromptTemplates.limit("abcdef", 3)).isEqualTo("abc");
        assertThat(PromptTemplates.limit("abc", 10)).isEqualTo("abc");
        assertThat(PromptTemplates.limit(null, 5)).isEmpty();
    }
}
