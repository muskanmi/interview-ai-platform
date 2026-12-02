package com.interviewai.resume.controller;

import com.interviewai.ai.dto.JobMatchDTO;
import com.interviewai.ai.dto.JobMatchRequest;
import com.interviewai.ai.dto.ResumeAnalysisDTO;
import com.interviewai.resume.entity.Resume;
import com.interviewai.resume.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Resume> uploadResume(@RequestParam MultipartFile file) {
        return ResponseEntity.ok(resumeService.uploadResume(file));
    }

    @GetMapping("/{id}/analysis")
    public ResponseEntity<ResumeAnalysisDTO> analyzeResume(@PathVariable Long id) {
        return ResponseEntity.ok(resumeService.analyzeResume(id));
    }

    /** Compares the resume with a pasted job description (ATS style match score). */
    @PostMapping("/{id}/job-match")
    public ResponseEntity<JobMatchDTO> analyzeJobMatch(
            @PathVariable Long id,
            @RequestBody @Valid JobMatchRequest request) {

        return ResponseEntity.ok(resumeService.analyzeJobMatch(id, request.jobDescription()));
    }
}
