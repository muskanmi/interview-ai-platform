package com.interviewai.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewai.ai.client.LlmGateway;
import com.interviewai.ai.dto.GeneratedFollowupDTO;
import com.interviewai.common.error.AiServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LlmGatewayTest {

    private ChatClient chatClient;
    private LlmGateway gateway;

    @BeforeEach
    void setUp() {
        chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        gateway = new LlmGateway(chatClient, new ObjectMapper());
    }

    private void reply(Object first, Object... more) {
        var stub = when(chatClient.prompt().system(anyString()).user(anyString()).call().content());
        if (first instanceof Throwable error) {
            stub.thenThrow(error);
            return;
        }
        var chain = stub.thenReturn((String) first);
        for (Object next : more) {
            chain = chain.thenReturn((String) next);
        }
    }

    @Test
    void parsesJsonWrappedInMarkdownFences() {
        reply("```json\n{\"question\": \"Why?\"}\n```");

        GeneratedFollowupDTO result = gateway.generateJson("system", "user", GeneratedFollowupDTO.class);

        assertThat(result.question()).isEqualTo("Why?");
    }

    @Test
    void retriesOnceWhenTheFirstReplyIsNotJson() {
        reply("Sorry, here you go", "{\"question\": \"Second try\"}");

        GeneratedFollowupDTO result = gateway.generateJson("system", "user", GeneratedFollowupDTO.class);

        assertThat(result.question()).isEqualTo("Second try");
    }

    @Test
    void failsCleanlyWhenEveryAttemptIsInvalid() {
        reply("nope", "still nope");

        assertThatThrownBy(() -> gateway.generateJson("system", "user", GeneratedFollowupDTO.class))
                .isInstanceOf(AiServiceException.class)
                .hasMessageContaining("unexpected response");
    }

    @Test
    void wrapsProviderFailures() {
        reply(new IllegalStateException("503 from provider"));

        assertThatThrownBy(() -> gateway.generateJson("system", "user", GeneratedFollowupDTO.class))
                .isInstanceOf(AiServiceException.class)
                .hasMessageContaining("temporarily unavailable");
    }

    @Test
    void emptyRepliesAreTreatedAsFailures() {
        reply("   ");

        assertThatThrownBy(() -> gateway.generateJson("system", "user", GeneratedFollowupDTO.class))
                .isInstanceOf(AiServiceException.class);
    }
}
