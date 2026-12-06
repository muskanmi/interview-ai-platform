package com.interviewai.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewai.interview.entity.InterviewSession;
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
}
