package com.interviewai.resume.controller;

import com.interviewai.ai.dto.JobMatchDTO;
import com.interviewai.ai.dto.JobMatchRequest;
import com.interviewai.ai.dto.ResumeAnalysisDTO;
import com.interviewai.auth.security.AuthUser;
import com.interviewai.resume.dto.ResumeSummaryDTO;
import com.interviewai.resume.entity.Resume;
import com.interviewai.resume.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Resume> uploadResume(
            @AuthenticationPrincipal AuthUser user,
            @RequestParam MultipartFile file) {

        return ResponseEntity.ok(resumeService.uploadResume(user.id(), file));
    }

    /** The signed-in user's uploaded resumes, newest first. */
    @GetMapping
    public ResponseEntity<List<ResumeSummaryDTO>> listResumes(@AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(resumeService.listResumes(user.id()));
    }

    @GetMapping("/{id}/analysis")
    public ResponseEntity<ResumeAnalysisDTO> analyzeResume(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long id) {

        return ResponseEntity.ok(resumeService.analyzeResume(user.id(), id));
    }

    /** Compares the resume with a pasted job description (ATS style match score). */
    @PostMapping("/{id}/job-match")
    public ResponseEntity<JobMatchDTO> analyzeJobMatch(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long id,
            @RequestBody @Valid JobMatchRequest request) {

        return ResponseEntity.ok(resumeService.analyzeJobMatch(user.id(), id, request.jobDescription()));
    }

    /** Deletes a resume together with the interviews that were created from it. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResume(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long id) {

        resumeService.deleteResume(user.id(), id);
        return ResponseEntity.noContent().build();
    }
}
