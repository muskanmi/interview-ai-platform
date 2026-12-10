package com.interviewai.interview.controller;

import com.interviewai.interview.dto.FinalReportDTO;
import com.interviewai.interview.service.InterviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read-only access to a report through its secret share token. No sign-in needed. */
@RestController
@RequestMapping("/api/public/reports")
public class PublicReportController {

    private final InterviewService interviewService;

    public PublicReportController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @GetMapping("/{token}")
    public ResponseEntity<FinalReportDTO> sharedReport(@PathVariable String token) {
        return ResponseEntity.ok(interviewService.getSharedReport(token));
    }
}
