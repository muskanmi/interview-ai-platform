package com.interviewai.interview;

import com.interviewai.interview.util.JsonExtractor;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JsonExtractorTest {

    @Test
    void returnsPlainJsonUnchanged() {
        assertThat(JsonExtractor.extract("{\"a\":1}")).isEqualTo("{\"a\":1}");
    }

    @Test
    void stripsMarkdownFences() {
        String raw = "```json\n{\"score\": 7, \"feedback\": \"ok\"}\n```";
        assertThat(JsonExtractor.extract(raw)).isEqualTo("{\"score\": 7, \"feedback\": \"ok\"}");
    }

    @Test
    void stripsFencesWithoutLanguageTag() {
        assertThat(JsonExtractor.extract("```\n{\"a\":1}\n```")).isEqualTo("{\"a\":1}");
    }

    @Test
    void ignoresTextAroundTheObject() {
        String raw = "Sure! Here is the result:\n{\"a\": {\"b\": 2}}\nHope that helps.";
        assertThat(JsonExtractor.extract(raw)).isEqualTo("{\"a\": {\"b\": 2}}");
    }

    @Test
    void handlesTopLevelArrays() {
        assertThat(JsonExtractor.extract("Result: [1, 2, 3] done")).isEqualTo("[1, 2, 3]");
    }

    @Test
    void prefersWhicheverBracketComesFirst() {
        assertThat(JsonExtractor.extract("{\"list\": [1, 2]}")).isEqualTo("{\"list\": [1, 2]}");
    }

    @Test
    void returnsTrimmedTextWhenThereIsNoJson() {
        assertThat(JsonExtractor.extract("  no json here  ")).isEqualTo("no json here");
    }

    @Test
    void handlesNull() {
        assertThat(JsonExtractor.extract(null)).isEmpty();
    }
}
