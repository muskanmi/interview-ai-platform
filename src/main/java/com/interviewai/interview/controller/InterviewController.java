package com.interviewai.interview.controller;

import com.interviewai.auth.security.AuthUser;
import com.interviewai.interview.dto.*;
import com.interviewai.interview.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    /** Starts an interview; the body (role, type, difficulty, ...) is optional. */
    @PostMapping("/start/{resumeId}")
    public ResponseEntity<SessionResponseDTO> startInterview(@AuthenticationPrincipal AuthUser user,
            
            @PathVariable Long resumeId,
            @RequestBody(required = false) @Valid StartInterviewRequest request) {

        return ResponseEntity.ok(interviewService.startInterview(user.id(), resumeId, request));
    }

    @GetMapping("/{sessionId}/question")
    public ResponseEntity<QuestionResponseDTO> getCurrentQuestion(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getCurrentQuestion(user.id(), sessionId));
    }

    @PostMapping("/{sessionId}/answer")
    public ResponseEntity<AnswerEvaluationDTO> submitAnswer(@AuthenticationPrincipal AuthUser user,
            
            @PathVariable Long sessionId,
            @RequestBody @Valid AnswerRequestDTO request) {

        return ResponseEntity.ok(interviewService.submitAnswer(user.id(), sessionId, request));
    }

    @GetMapping("/{sessionId}/status")
    public ResponseEntity<InterviewStatusDTO> getStatus(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getStatus(user.id(), sessionId));
    }

    @GetMapping("/{sessionId}/history")
    public ResponseEntity<List<InterviewHistoryDTO>> getHistory(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getHistory(user.id(), sessionId));
    }

    @GetMapping("/{sessionId}/dashboard")
    public ResponseEntity<InterviewDashboardDTO> getDashboard(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getDashboard(user.id(), sessionId));
    }

    /** Generates a follow-up for the question that was just answered. */
    @PostMapping("/{sessionId}/followup")
    public ResponseEntity<FollowupQuestionDTO> generateFollowup(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.generateFollowupQuestion(user.id(), sessionId));
    }

    @PostMapping("/followup/{followupId}/answer")
    public ResponseEntity<AnswerEvaluationDTO> submitFollowupAnswer(@AuthenticationPrincipal AuthUser user,
            
            @PathVariable Long followupId,
            @RequestBody @Valid AnswerRequestDTO request) {

        return ResponseEntity.ok(
                interviewService.evaluateFollowupAnswer(user.id(), followupId, request.getAnswer()));
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<InterviewCompleteResponseDTO> completeInterview(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.completeInterview(user.id(), sessionId));
    }

    @GetMapping("/{sessionId}/final-report")
    public ResponseEntity<FinalReportDTO> getFinalReport(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getFinalReport(user.id(), sessionId));
    }

    /** The signed-in user's interviews, newest first. */
    @GetMapping
    public ResponseEntity<List<InterviewSummaryDTO>> listInterviews(@AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(interviewService.listInterviews(user.id()));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> deleteInterview(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {

        interviewService.deleteInterview(user.id(), sessionId);
        return ResponseEntity.noContent().build();
    }

    /** Starts a fresh interview with the same resume and settings. */
    @PostMapping("/{sessionId}/retake")
    public ResponseEntity<SessionResponseDTO> retake(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.retakeInterview(user.id(), sessionId));
    }

    /** Turns on the public link for a finished interview's report. */
    @PostMapping("/{sessionId}/share")
    public ResponseEntity<Map<String, String>> share(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(Map.of("token", interviewService.shareReport(user.id(), sessionId)));
    }

    @DeleteMapping("/{sessionId}/share")
    public ResponseEntity<Void> unshare(@AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId) {
        interviewService.unshareReport(user.id(), sessionId);
        return ResponseEntity.noContent().build();
    }
}
