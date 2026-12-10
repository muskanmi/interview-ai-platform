package com.interviewai.auth.security;

import com.interviewai.common.ratelimit.SlidingWindowRateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Limits how often one user can trigger the paid AI endpoints. Runs after
 * authentication so the limit is per user, falling back to the client IP.
 */
public class RateLimitFilter extends OncePerRequestFilter {

    /** Endpoints that call the language model. */
    private static final List<Pattern> AI_ENDPOINTS = List.of(
            Pattern.compile("POST /api/resumes/upload"),
            Pattern.compile("POST /api/resumes/\\d+/job-match"),
            Pattern.compile("GET /api/resumes/\\d+/analysis"),
            Pattern.compile("POST /api/interviews/start/\\d+"),
            Pattern.compile("POST /api/interviews/\\d+/answer"),
            Pattern.compile("POST /api/interviews/\\d+/followup"),
            Pattern.compile("POST /api/interviews/followup/\\d+/answer"),
            Pattern.compile("POST /api/interviews/\\d+/retake"),
            Pattern.compile("POST /api/interviews/\\d+/complete")
    );

    private final SlidingWindowRateLimiter limiter;

    public RateLimitFilter(SlidingWindowRateLimiter limiter) {
        this.limiter = limiter;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        if (isAiEndpoint(request)) {
            SlidingWindowRateLimiter.Decision decision = limiter.tryAcquire(clientKey(request));

            if (!decision.allowed()) {
                response.setStatus(429);
                response.setHeader("Retry-After", String.valueOf(decision.retryAfterSeconds()));
                response.setContentType("application/json");
                response.getWriter().write(
                        "{\"status\":429,\"error\":\"Too Many Requests\",\"message\":"
                                + "\"You are sending requests too quickly. Please wait "
                                + decision.retryAfterSeconds() + " seconds and try again.\"}");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    static boolean matchesAiEndpoint(String method, String path) {
        String signature = method + " " + path;
        return AI_ENDPOINTS.stream().anyMatch(pattern -> pattern.matcher(signature).matches());
    }

    private boolean isAiEndpoint(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return matchesAiEndpoint(request.getMethod(), path);
    }

    private String clientKey(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof AuthUser user) {
            return "user:" + user.id();
        }

        return "ip:" + request.getRemoteAddr();
    }
}
