package com.interviewai.stats.controller;

import com.interviewai.auth.security.AuthUser;
import com.interviewai.stats.dto.StatsDTO;
import com.interviewai.stats.service.StatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    /** Progress numbers, trend, strongest/weakest topics and badges for the signed-in user. */
    @GetMapping
    public ResponseEntity<StatsDTO> stats(@AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(statsService.statsFor(user.id()));
    }
}
