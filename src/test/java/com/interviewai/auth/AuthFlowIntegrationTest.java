package com.interviewai.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewai.interview.entity.InterviewReport;
import com.interviewai.interview.entity.InterviewSession;
import com.interviewai.interview.repository.InterviewReportRepository;
import com.interviewai.interview.repository.InterviewSessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired InterviewSessionRepository sessions;
    @Autowired InterviewReportRepository reports;

    private String register(String email) throws Exception {
        String body = mapper.writeValueAsString(java.util.Map.of(
                "name", "Test User", "email", email, "password", "password123"));

        String json = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = mapper.readTree(json);
        return node.get("token").asText();
    }

    @Test
    void protectedEndpointsRequireAToken() throws Exception {
        mvc.perform(get("/api/interviews")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/resumes")).andExpect(status().isUnauthorized());
    }

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void registerLoginAndMe() throws Exception {
        String email = "flow-" + UUID.randomUUID() + "@example.com";
        String token = register(email);

        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));

        String login = mapper.writeValueAsString(java.util.Map.of("email", email, "password", "password123"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(login))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void duplicateEmailIsRejectedAndBadPasswordIs401() throws Exception {
        String email = "dup-" + UUID.randomUUID() + "@example.com";
        register(email);

        String again = mapper.writeValueAsString(java.util.Map.of(
                "name", "Other", "email", email, "password", "password123"));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(again))
                .andExpect(status().isConflict());

        String wrong = mapper.writeValueAsString(java.util.Map.of("email", email, "password", "wrong-password"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(wrong))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void weakPasswordIsRejected() throws Exception {
        String body = mapper.writeValueAsString(java.util.Map.of(
                "name", "Test", "email", "weak-" + UUID.randomUUID() + "@example.com", "password", "123"));

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void usersCannotSeeEachOthersInterviews() throws Exception {
        String owner = register("owner-" + UUID.randomUUID() + "@example.com");
        String intruder = register("intruder-" + UUID.randomUUID() + "@example.com");

        long ownerId = mapper.readTree(mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + owner))
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        InterviewSession session = sessions.save(InterviewSession.builder()
                .userId(ownerId).resumeId(1L).startedAt(LocalDateTime.now())
                .currentQuestionIndex(0).totalQuestions(3).completed(false).build());

        mvc.perform(get("/api/interviews").header("Authorization", "Bearer " + owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/interviews").header("Authorization", "Bearer " + intruder))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(get("/api/interviews/" + session.getId() + "/status").header("Authorization", "Bearer " + intruder))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/interviews/" + session.getId()).header("Authorization", "Bearer " + intruder))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/interviews/" + session.getId()).header("Authorization", "Bearer " + owner))
                .andExpect(status().isNoContent());
    }

    @Test
    void profileUpdatePasswordChangeStatsAndAccountDeletion() throws Exception {
        String email = "acct-" + UUID.randomUUID() + "@example.com";
        String token = register(email);
        String auth = "Bearer " + token;

        mvc.perform(put("/api/auth/me").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"New Name\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));

        mvc.perform(get("/api/stats").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInterviews").value(0))
                .andExpect(jsonPath("$.badges", hasSize(8)));

        mvc.perform(post("/api/auth/change-password").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"nope-nope\",\"newPassword\":\"another-pass1\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/auth/change-password").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"password123\",\"newPassword\":\"another-pass1\"}"))
                .andExpect(status().isNoContent());

        String newLogin = mapper.writeValueAsString(java.util.Map.of("email", email, "password", "another-pass1"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(newLogin))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/auth/me").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"wrong-pass\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/api/auth/me").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"password\":\"another-pass1\"}"))
                .andExpect(status().isNoContent());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(newLogin))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reportCanBeSharedPubliclyAndUnshared() throws Exception {
        String token = register("share-" + UUID.randomUUID() + "@example.com");
        String auth = "Bearer " + token;
        long userId = mapper.readTree(mvc.perform(get("/api/auth/me").header("Authorization", auth))
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        InterviewSession session = sessions.save(InterviewSession.builder()
                .userId(userId).resumeId(1L).startedAt(LocalDateTime.now())
                .currentQuestionIndex(3).totalQuestions(3).completed(true).targetRole("Backend").build());

        // Not finished yet: nothing to share.
        mvc.perform(post("/api/interviews/" + session.getId() + "/share").header("Authorization", auth))
                .andExpect(status().isBadRequest());

        reports.save(InterviewReport.builder()
                .sessionId(session.getId()).averageScore(7.5).overallSummary("Good")
                .strengths("A").weaknesses("B").recommendations("C").createdAt(LocalDateTime.now()).build());

        String shared = mvc.perform(post("/api/interviews/" + session.getId() + "/share").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String shareToken = mapper.readTree(shared).get("token").asText();

        // Anyone with the link can read it, without signing in.
        mvc.perform(get("/api/public/reports/" + shareToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageScore").value(7.5));

        mvc.perform(delete("/api/interviews/" + session.getId() + "/share").header("Authorization", auth))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/public/reports/" + shareToken)).andExpect(status().isNotFound());
    }
}
