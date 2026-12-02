package com.interviewai.interview.controller;

import com.interviewai.interview.dto.*;
import com.interviewai.interview.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    /** Starts an interview; the body (role, type, difficulty, ...) is optional. */
    @PostMapping("/start/{resumeId}")
    public ResponseEntity<SessionResponseDTO> startInterview(
            @PathVariable Long resumeId,
            @RequestBody(required = false) @Valid StartInterviewRequest request) {

        return ResponseEntity.ok(interviewService.startInterview(resumeId, request));
    }

    @GetMapping("/{sessionId}/question")
    public ResponseEntity<QuestionResponseDTO> getCurrentQuestion(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getCurrentQuestion(sessionId));
    }

    @PostMapping("/{sessionId}/answer")
    public ResponseEntity<AnswerEvaluationDTO> submitAnswer(
            @PathVariable Long sessionId,
            @RequestBody @Valid AnswerRequestDTO request) {

        return ResponseEntity.ok(interviewService.submitAnswer(sessionId, request));
    }

    @GetMapping("/{sessionId}/status")
    public ResponseEntity<InterviewStatusDTO> getStatus(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getStatus(sessionId));
    }

    @GetMapping("/{sessionId}/history")
    public ResponseEntity<List<InterviewHistoryDTO>> getHistory(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getHistory(sessionId));
    }

    @GetMapping("/{sessionId}/dashboard")
    public ResponseEntity<InterviewDashboardDTO> getDashboard(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getDashboard(sessionId));
    }

    /** Generates a follow-up for the question that was just answered. */
    @PostMapping("/{sessionId}/followup")
    public ResponseEntity<FollowupQuestionDTO> generateFollowup(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.generateFollowupQuestion(sessionId));
    }

    @PostMapping("/followup/{followupId}/answer")
    public ResponseEntity<AnswerEvaluationDTO> submitFollowupAnswer(
            @PathVariable Long followupId,
            @RequestBody @Valid AnswerRequestDTO request) {

        return ResponseEntity.ok(
                interviewService.evaluateFollowupAnswer(followupId, request.getAnswer()));
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<InterviewCompleteResponseDTO> completeInterview(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.completeInterview(sessionId));
    }

    @GetMapping("/{sessionId}/final-report")
    public ResponseEntity<FinalReportDTO> getFinalReport(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getFinalReport(sessionId));
    }
}
