package com.interviewai.common;

import com.interviewai.common.error.AiServiceException;
import com.interviewai.common.error.BadRequestException;
import com.interviewai.common.error.GlobalExceptionHandler;
import com.interviewai.common.error.ResourceNotFoundException;
import com.interviewai.common.error.TooManyRequestsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    @RestController
    static class FailingController {

        @GetMapping("/missing")
        String missing() {
            throw new ResourceNotFoundException("Interview not found");
        }

        @GetMapping("/bad")
        String bad() {
            throw new BadRequestException("Interview already completed");
        }

        @GetMapping("/ai")
        String ai() {
            throw new AiServiceException("The AI service is unavailable", new RuntimeException("boom"));
        }

        @GetMapping("/limited")
        String limited() {
            throw new TooManyRequestsException("Slow down", 12);
        }

        @GetMapping("/crash")
        String crash() {
            throw new IllegalStateException("secret internal detail");
        }
    }

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new FailingController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void notFoundBecomes404() throws Exception {
        mockMvc.perform(get("/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Interview not found"))
                .andExpect(jsonPath("$.path").value("/missing"));
    }

    @Test
    void badRequestBecomes400() throws Exception {
        mockMvc.perform(get("/bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Interview already completed"));
    }

    @Test
    void aiFailureBecomes502() throws Exception {
        mockMvc.perform(get("/ai"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("The AI service is unavailable"));
    }

    @Test
    void rateLimitBecomes429WithRetryAfter() throws Exception {
        mockMvc.perform(get("/limited"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "12"));
    }

    @Test
    void unexpectedErrorsDoNotLeakDetails() throws Exception {
        mockMvc.perform(get("/crash"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong. Please try again."));
    }

    @Test
    void unsupportedMethodKeepsItsOwnStatus() throws Exception {
        mockMvc.perform(post("/missing"))
                .andExpect(status().isMethodNotAllowed());
    }
}
