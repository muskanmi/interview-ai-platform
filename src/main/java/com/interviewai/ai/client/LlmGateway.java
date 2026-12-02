package com.interviewai.ai.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewai.common.error.AiServiceException;
import com.interviewai.interview.util.JsonExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/**
 * Single entry point for calls to the language model. It keeps provider
 * details in one place and makes replies dependable: JSON is recovered from
 * markdown fences, a malformed reply is retried once, and every failure
 * surfaces as an {@link AiServiceException} the API can report cleanly.
 */
@Component
public class LlmGateway {

    private static final Logger log = LoggerFactory.getLogger(LlmGateway.class);

    private static final int MAX_ATTEMPTS = 2;

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public LlmGateway(ChatClient chatClient, ObjectMapper objectMapper) {
        this.chatClient = chatClient;
        this.objectMapper = objectMapper;
    }

    public <T> T generateJson(String system, String user, Class<T> type) {
        JsonProcessingException lastError = null;

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String raw = call(system, user);

            try {
                T value = objectMapper.readValue(JsonExtractor.extract(raw), type);

                if (value != null) {
                    return value;
                }
            } catch (JsonProcessingException e) {
                lastError = e;
            }

            log.warn("AI reply was not valid {} JSON (attempt {} of {})",
                    type.getSimpleName(), attempt, MAX_ATTEMPTS);
        }

        throw new AiServiceException(
                "The AI service returned an unexpected response. Please try again.", lastError);
    }

    private String call(String system, String user) {
        try {
            String content = chatClient.prompt()
                    .system(system)
                    .user(user)
                    .call()
                    .content();

            if (content == null || content.isBlank()) {
                throw new AiServiceException("The AI service returned an empty response.", null);
            }

            return content;

        } catch (AiServiceException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new AiServiceException(
                    "The AI service is temporarily unavailable. Please try again in a moment.", e);
        }
    }
}
