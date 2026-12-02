package com.interviewai.common.error;

/** The AI provider failed or returned something that could not be used. */
public class AiServiceException extends RuntimeException {

    public AiServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
