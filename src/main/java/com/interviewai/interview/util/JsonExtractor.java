package com.interviewai.interview.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pulls the JSON payload out of an LLM reply. Models often wrap JSON in
 * markdown fences or add a sentence before and after it, which breaks a plain
 * {@code readValue}. This keeps only the outermost JSON object or array.
 */
public final class JsonExtractor {

    private static final Pattern FENCE =
            Pattern.compile("```(?:json|JSON)?\\s*(.*?)```", Pattern.DOTALL);

    private JsonExtractor() {
    }

    public static String extract(String raw) {
        if (raw == null) {
            return "";
        }

        String text = raw.trim();

        Matcher fenced = FENCE.matcher(text);
        if (fenced.find()) {
            text = fenced.group(1).trim();
        }

        int objectStart = text.indexOf('{');
        int arrayStart = text.indexOf('[');

        int start;
        char close;

        if (objectStart >= 0 && (arrayStart < 0 || objectStart < arrayStart)) {
            start = objectStart;
            close = '}';
        } else if (arrayStart >= 0) {
            start = arrayStart;
            close = ']';
        } else {
            return text;
        }

        int end = text.lastIndexOf(close);

        if (end < start) {
            return text;
        }

        return text.substring(start, end + 1);
    }
}
